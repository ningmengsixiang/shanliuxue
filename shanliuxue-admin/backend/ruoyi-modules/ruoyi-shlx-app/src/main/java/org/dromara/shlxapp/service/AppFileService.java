package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import jakarta.servlet.http.HttpServletResponse;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.shlxapp.support.AppView;
import org.dromara.system.service.ShlxFileService;
import org.dromara.system.service.ShlxFileStorage;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 闪留学 App 端-文件签名直传（API-002-app 2.0.0：API-APP-FILE-001 / API-APP-FILE-002）。
 *
 * <p>流程：POST /app/files/upload-url 按 purpose 限定类型/大小签发短时签名 PUT URL 并建 slx_file 记录
 * （sha256 为空表示未上传）→ 客户端 PUT 到 uploadUrl（本地签名存储 {@link ShlxFileStorage} 边写边算 SHA-256）→
 * POST /app/files/{fileId}/complete 校验归属/已上传/可选 checksum 后返回 status=READY。
 * 敏感用途（证件/学历/汇款/offer 凭证）is_private=1，读取需短时签名 URL；公开用途可用 /app/files/{fileId}/content 直读。</p>
 */
@Service
public class AppFileService {

    private static final String TENANT = "000000";
    private static final long MB = 1024L * 1024L;

    private record Rule(Set<String> types, long maxBytes, boolean privateFile) {
    }

    private static final Map<String, Rule> RULES = Map.ofEntries(
        Map.entry("STUDENT_CERT_FRONT", new Rule(Set.of("image/jpeg", "image/png"), 5 * MB, true)),
        Map.entry("STUDENT_CERT_BACK", new Rule(Set.of("image/jpeg", "image/png"), 5 * MB, true)),
        Map.entry("TEACHER_CERT", new Rule(Set.of("image/jpeg", "image/png"), 5 * MB, true)),
        Map.entry("EDUCATION_CERT", new Rule(Set.of("image/jpeg", "image/png", "application/pdf"), 10 * MB, true)),
        Map.entry("REMITTANCE_PROOF", new Rule(Set.of("image/jpeg", "image/png", "application/pdf"), 10 * MB, true)),
        Map.entry("OFFER_PROOF", new Rule(Set.of("image/jpeg", "image/png"), 5 * MB, true)),
        Map.entry("POST_IMAGE", new Rule(Set.of("image/jpeg", "image/png", "image/webp"), 10 * MB, false)),
        Map.entry("AI_IMAGE", new Rule(Set.of("image/jpeg", "image/png"), 5 * MB, false)),
        Map.entry("TRANSLATE_IMAGE", new Rule(Set.of("image/jpeg", "image/png"), 10 * MB, false)),
        Map.entry("AVATAR", new Rule(Set.of("image/jpeg", "image/png"), 2 * MB, false)),
        Map.entry("OTHER", new Rule(Set.of("image/jpeg", "image/png", "application/pdf"), 10 * MB, false)));

    private final JdbcTemplate jdbc;
    private final ShlxFileStorage storage;

    public AppFileService(JdbcTemplate jdbc, ShlxFileStorage storage) {
        this.jdbc = jdbc;
        this.storage = storage;
    }

    // ---------------------------------------------------------------- API-APP-FILE-001

    public Map<String, Object> createUploadTicket(long userId, Map<String, Object> body) {
        String purpose = AppView.str(body.get("purpose"));
        if (purpose == null || purpose.isBlank()) {
            throw new ServiceException("purpose 不能为空", 40001);
        }
        Rule rule = RULES.get(purpose);
        if (rule == null) {
            throw new ServiceException("purpose 不合法：" + purpose, 40001);
        }
        String contentType = normalizeMime(AppView.str(body.get("contentType")));
        if (contentType == null || contentType.isEmpty()) {
            throw new ServiceException("contentType 不能为空", 40001);
        }
        if (contentType.length() > 100) {
            throw new ServiceException("contentType 不能超过 100 个字符", 40001);
        }
        if (!rule.types().contains(contentType)) {
            throw new ServiceException("该用途不支持此文件类型：" + contentType, 40002);
        }
        Long fileSize = parseLong(body.get("fileSize"));
        if (fileSize == null) {
            throw new ServiceException("fileSize 不能为空", 40001);
        }
        if (fileSize <= 0) {
            throw new ServiceException("fileSize 必须为正整数", 40001);
        }
        if (fileSize > rule.maxBytes()) {
            throw new ServiceException("文件大小超过上限（" + (rule.maxBytes() / MB) + "MB）", 40002);
        }
        String fileName = AppView.str(body.get("fileName"));
        if (fileName == null || fileName.isBlank()) {
            fileName = "file";
        }
        if (fileName.length() > 200) {
            fileName = fileName.substring(0, 200);
        }

        long fileId = IdWorker.getId();
        String ossKey = storage.logicalKey(purpose, fileId);
        LocalDateTime ts = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
        jdbc.update("insert into slx_file (id, tenant_id, biz_type, biz_id, file_name, oss_key, mime, size, sha256, is_private, "
                + "create_dept, create_by, create_time, update_by, update_time) values (?,?,?,null,?,?,?,?,null,?,null,?,?,?,?)",
            fileId, TENANT, purpose, fileName, ossKey, contentType, fileSize, rule.privateFile() ? 1 : 0, userId, ts, userId, ts);

        long exp = storage.expiresAtEpoch(storage.uploadExpireSeconds());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("fileId", String.valueOf(fileId));
        out.put("uploadUrl", storage.uploadUrl("/app/files", fileId, null));
        out.put("method", "PUT");
        Map<String, Object> headers = new LinkedHashMap<>();
        headers.put("Content-Type", contentType);
        out.put("headers", headers);
        out.put("expiresAt", storage.isoFromEpoch(exp));
        return out;
    }

    // ---------------------------------------------------------------- 签名直传目标（uploadUrl）

    public Map<String, Object> putContent(String fileIdRaw, Long expires, String sig, String contentTypeHeader, InputStream body) {
        long fileId = parseFileId(fileIdRaw);
        if (!storage.verify(String.valueOf(fileId), "PUT", expires, sig)) {
            throw new ServiceException("上传地址无效或已过期", 40002);
        }
        Map<String, Object> row = load(fileId);
        if (row == null) {
            throw new ServiceException("文件不存在", 40401);
        }
        if (row.get("sha256") != null) {
            throw new ServiceException("文件已上传完成，不可覆盖", 40901);
        }
        String mime = AppView.str(row.get("mime"));
        if (contentTypeHeader != null && !contentTypeHeader.isBlank()) {
            String actual = normalizeMime(contentTypeHeader);
            if (!actual.equalsIgnoreCase(mime)) {
                throw new ServiceException("Content-Type 与申请不一致（申请 " + mime + "，实际 " + actual + "）", 40002);
            }
        }
        long declaredSize = parseLong(row.get("size")) == null ? 0L : parseLong(row.get("size"));
        String ossKey = AppView.str(row.get("oss_key"));
        ShlxFileStorage.Stored stored = storage.store(ossKey, body, declaredSize);
        if (stored.size() != declaredSize) {
            storage.delete(ossKey);
            throw new ServiceException("文件大小与申请不一致（声明 " + declaredSize + " 字节，实际 " + stored.size() + " 字节）", 40002);
        }
        jdbc.update("update slx_file set sha256 = ?, update_time = ? where id = ?",
            stored.sha256(), LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS), fileId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("fileId", String.valueOf(fileId));
        out.put("size", stored.size());
        out.put("sha256", stored.sha256());
        return out;
    }

    // ---------------------------------------------------------------- API-APP-FILE-002

    public Map<String, Object> complete(long userId, String fileIdRaw, Map<String, Object> body) {
        long fileId = parseFileId(fileIdRaw);
        Map<String, Object> row = load(fileId);
        if (row == null || AppView.longVal(row.get("create_by")) == null || AppView.longVal(row.get("create_by")) != userId) {
            throw new ServiceException("文件不存在", 40401);
        }
        String sha = AppView.str(row.get("sha256"));
        String ossKey = AppView.str(row.get("oss_key"));
        if (sha == null || sha.isBlank() || !storage.exists(ossKey)) {
            throw new ServiceException("文件尚未上传完成", 40002);
        }
        String checksum = body == null ? null : AppView.str(body.get("checksum"));
        if (checksum != null && !checksum.isBlank()) {
            String c = checksum.trim().toLowerCase(Locale.ROOT);
            if (c.startsWith("sha256:")) {
                c = c.substring(7).trim();
            }
            if (!c.matches("^[0-9a-f]{64}$")) {
                throw new ServiceException("checksum 必须为 64 位十六进制 SHA-256", 40001);
            }
            if (!c.equalsIgnoreCase(sha)) {
                throw new ServiceException("文件校验和不一致", 40002);
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("fileId", String.valueOf(fileId));
        out.put("status", "READY");
        return out;
    }

    // ---------------------------------------------------------------- 读取（公开直读 / 私有短时签名）

    public void getContent(String fileIdRaw, Long expires, String sig, String wm, HttpServletResponse response) {
        long fileId = parseFileId(fileIdRaw);
        Map<String, Object> row = load(fileId);
        if (row == null) {
            throw new ServiceException("文件不存在", 40401);
        }
        String ossKey = AppView.str(row.get("oss_key"));
        if (row.get("sha256") == null || !storage.exists(ossKey)) {
            throw new ServiceException("文件不存在或尚未上传完成", 40401);
        }
        boolean isPrivate = AppView.intVal(row.get("is_private")) != null && AppView.intVal(row.get("is_private")) == 1;
        if (isPrivate && !storage.verify(String.valueOf(fileId), "GET", expires, sig)) {
            throw new ServiceException("预览地址无效或已过期", 40301);
        }
        String mime = AppView.str(row.get("mime"));
        byte[] bytes = storage.readAll(ossKey);
        if (wm != null && !wm.isBlank()) {
            bytes = storage.watermarkIfImage(bytes, mime, wm);
        }
        ShlxFileService.writeFile(response, bytes, mime, AppView.str(row.get("file_name")), isPrivate);
    }

    // ---------------------------------------------------------------- 工具

    private Map<String, Object> load(long fileId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_file where tenant_id = ? and id = ? limit 1", TENANT, fileId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private static long parseFileId(String raw) {
        if (raw == null || !raw.trim().matches("\\d{1,19}")) {
            throw new ServiceException("fileId 必须为数字字符串", 40001);
        }
        return Long.parseLong(raw.trim());
    }

    private static Long parseLong(Object raw) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof Number n) {
            return n.longValue();
        }
        String s = String.valueOf(raw).trim();
        if (s.isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(s);
        } catch (NumberFormatException e) {
            throw new ServiceException("fileSize 必须为整数", 40001);
        }
    }

    static String normalizeMime(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim().toLowerCase(Locale.ROOT);
        int i = s.indexOf(';');
        if (i >= 0) {
            s = s.substring(0, i).trim();
        }
        return s;
    }
}