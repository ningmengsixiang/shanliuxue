package org.dromara.system.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.redis.utils.RedisUtils;
import org.dromara.common.satoken.utils.LoginHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static org.dromara.system.service.ShlxContentSupport.currentTenant;
import static org.dromara.system.service.ShlxContentSupport.intVal;
import static org.dromara.system.service.ShlxContentSupport.iso;
import static org.dromara.system.service.ShlxContentSupport.now;
import static org.dromara.system.service.ShlxContentSupport.optBool;
import static org.dromara.system.service.ShlxContentSupport.optStr;
import static org.dromara.system.service.ShlxContentSupport.parseId;
import static org.dromara.system.service.ShlxContentSupport.parseNullableId;
import static org.dromara.system.service.ShlxContentSupport.reqStr;
import static org.dromara.system.service.ShlxContentSupport.strVal;

/**
 * 闪留学管理端-文件直传凭证与预览（API-001-FIELDS-004 §2.13 / §3.42–3.43）：
 * API-FILE-UPLOAD-TOKEN（POST /shlx/files/upload-token）与 API-FILE-PREVIEW（GET /shlx/files/{id}/preview）。
 *
 * <p>签名直传/读取由 {@link ShlxFileStorage} 承载；文件记录落 slx_file；私有文件预览需 X-Sensitive-Token
 * （Redis 键 {@code shlx:sensitive_token:<token>} 的值为操作人 userId，由 OTP 流程签发——A8 未实现前由自验脚本模拟写入），
 * 并写 slx_sensitive_access_log。</p>
 */
@Service
public class ShlxFileService {

    /** NFR-005 单文件上限 500MB。 */
    private static final long MAX_SIZE = 524288000L;
    private static final String SENSITIVE_TOKEN_PREFIX = "shlx:sensitive_token:";
    private static final Set<String> PURPOSES = Set.of(
        "STUDENT_CERT_FRONT", "STUDENT_CERT_BACK", "TEACHER_CERT", "EDUCATION_CERT", "REMITTANCE_PROOF",
        "OFFER_PROOF", "POST_IMAGE", "AI_IMAGE", "TRANSLATE_IMAGE", "AVATAR", "OTHER");
    private static final Set<String> SUPPORTED_TYPES = Set.of(
        "image/jpeg", "image/png", "image/webp", "image/gif", "image/bmp",
        "application/pdf",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.ms-excel",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "text/csv",
        "application/zip", "application/x-zip-compressed",
        "video/mp4", "video/quicktime");

    private final JdbcTemplate jdbc;
    private final ShlxFileStorage storage;

    public ShlxFileService(JdbcTemplate jdbc, ShlxFileStorage storage) {
        this.jdbc = jdbc;
        this.storage = storage;
    }

    // ---------------------------------------------------------------- API-FILE-UPLOAD-TOKEN

    public Map<String, Object> createUploadToken(Map<String, Object> body) {
        String fileName = reqStr(body, "fileName", "fileName", 200);
        String contentType = normalizeMime(reqStr(body, "contentType", "contentType", 100));
        if (!SUPPORTED_TYPES.contains(contentType)) {
            throw new ServiceException("不支持的文件类型：" + contentType, 70002);
        }
        Long fileSize = optLong(body, "fileSize");
        if (fileSize == null) {
            throw new ServiceException("fileSize 不能为空", 40001);
        }
        if (fileSize < 1) {
            throw new ServiceException("fileSize 必须 ≥ 1", 40001);
        }
        if (fileSize > MAX_SIZE) {
            throw new ServiceException("文件大小超过上限（500MB）", 70001);
        }
        String sha256 = optStr(body, "sha256", "sha256", 64);
        if (sha256 != null && !sha256.toLowerCase(Locale.ROOT).matches("^[0-9a-f]{64}$")) {
            throw new ServiceException("sha256 必须为 64 位十六进制", 40001);
        }
        String bizType = optStr(body, "bizType", "bizType", 50);
        Long bizId = parseNullableId(body.get("bizId"), "bizId");
        boolean isPrivate = Boolean.TRUE.equals(optBool(body, "isPrivate", "isPrivate", Boolean.FALSE));
        String purpose = optStr(body, "purpose", "purpose", 40);
        if (purpose != null && !PURPOSES.contains(purpose)) {
            throw new ServiceException("purpose 不合法", 40001);
        }

        String tenant = currentTenant();
        long fileId = IdWorker.getId();
        String bizForPath = bizType != null ? bizType : (purpose != null ? purpose : "misc");
        String ossKey = storage.logicalKey(bizForPath, fileId);
        LocalDateTime ts = now();
        Long userId = LoginHelper.getUserId();
        Long deptId = LoginHelper.getDeptId();
        jdbc.update("insert into slx_file (id, tenant_id, biz_type, biz_id, file_name, oss_key, mime, size, sha256, is_private, "
                + "create_dept, create_by, create_time, update_by, update_time) values (?,?,?,?,?,?,?,?,null,?,?,?,?,?,?)",
            fileId, tenant, bizType, bizId, fileName, ossKey, contentType, fileSize, isPrivate ? 1 : 0,
            deptId, userId, ts, userId, ts);

        long exp = storage.expiresAtEpoch(storage.uploadExpireSeconds());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("fileId", String.valueOf(fileId));
        out.put("uploadUrl", storage.uploadUrl("/shlx/files", fileId, sha256));
        out.put("method", "PUT");
        Map<String, Object> headers = new LinkedHashMap<>();
        headers.put("Content-Type", contentType);
        out.put("headers", headers);
        out.put("expiresAt", storage.isoFromEpoch(exp));
        return out;
    }

    // ---------------------------------------------------------------- API-FILE-PREVIEW

    public Map<String, Object> preview(String idRaw, String sensitiveToken, String ip) {
        long fileId = parseId(idRaw, "id");
        String tenant = currentTenant();
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_file where tenant_id = ? and id = ? limit 1", tenant, fileId);
        if (rows.isEmpty()) {
            throw new ServiceException("文件不存在", 40401);
        }
        Map<String, Object> row = rows.get(0);
        String ossKey = strVal(row.get("oss_key"));
        if (row.get("sha256") == null || !storage.exists(ossKey)) {
            throw new ServiceException("文件尚未上传完成，无法预览", 40002);
        }
        boolean isPrivate = intVal(row.get("is_private")) != null && intVal(row.get("is_private")) == 1;
        Long operatorId = LoginHelper.getUserId();
        String operatorName = LoginHelper.getUsername();
        if (operatorName == null || operatorName.isBlank()) {
            operatorName = operatorId == null ? "unknown" : String.valueOf(operatorId);
        }
        LocalDateTime ts = now();
        String watermarkText = operatorName + " " + ts.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        if (isPrivate) {
            verifySensitiveToken(sensitiveToken, operatorId);
            Long deptId = LoginHelper.getDeptId();
            jdbc.update("insert into slx_sensitive_access_log (id, tenant_id, operator_id, scene, biz_type, biz_id, fields, reason, "
                    + "request_id, ip, create_dept, create_by, create_time, update_by, update_time) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                IdWorker.getId(), tenant, operatorId, "FILE_PREVIEW", "slx_file", fileId, "previewUrl",
                "管理端预览私有文件", null, ip, deptId, operatorId, ts, operatorId, ts);
        }
        long ttl = storage.previewExpireSeconds();
        long exp = storage.expiresAtEpoch(ttl);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("fileId", String.valueOf(fileId));
        out.put("fileName", strVal(row.get("file_name")));
        out.put("mime", strVal(row.get("mime")));
        out.put("isPrivate", isPrivate);
        out.put("previewUrl", storage.signedUrl("/shlx/files", fileId, ttl, watermarkText));
        out.put("expiresAt", storage.isoFromEpoch(exp));
        out.put("watermarkText", watermarkText);
        out.put("expiresInSeconds", ttl);
        return out;
    }

    private void verifySensitiveToken(String token, Long operatorId) {
        if (token == null || token.isBlank()) {
            throw new ServiceException("敏感文件预览需要二次验证（X-Sensitive-Token）", 40103);
        }
        Object bound = RedisUtils.getCacheObject(SENSITIVE_TOKEN_PREFIX + token.trim());
        if (bound == null || operatorId == null || !String.valueOf(operatorId).equals(String.valueOf(bound))) {
            throw new ServiceException("敏感验证令牌无效或已过期", 40103);
        }
    }

    // ---------------------------------------------------------------- 签名直传 / 读取（uploadUrl / previewUrl 的目标）

    public Map<String, Object> putContent(String idRaw, Long expires, String sig, String declaredSha256,
                                          String contentTypeHeader, InputStream body) {
        long fileId = parseId(idRaw, "id");
        if (!storage.verify(String.valueOf(fileId), "PUT", expires, sig)) {
            throw new ServiceException("上传地址无效或已过期", 40002);
        }
        String tenant = currentTenant();
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_file where tenant_id = ? and id = ? limit 1", tenant, fileId);
        if (rows.isEmpty()) {
            throw new ServiceException("文件不存在", 40401);
        }
        Map<String, Object> row = rows.get(0);
        if (row.get("sha256") != null) {
            throw new ServiceException("文件已上传完成，不可覆盖", 40901);
        }
        String mime = strVal(row.get("mime"));
        if (contentTypeHeader != null && !contentTypeHeader.isBlank()) {
            String actual = normalizeMime(contentTypeHeader);
            if (!actual.equalsIgnoreCase(mime)) {
                throw new ServiceException("Content-Type 与申请不一致（申请 " + mime + "，实际 " + actual + "）", 40002);
            }
        }
        long declaredSize = intVal(row.get("size")) == null ? 0L : Long.parseLong(String.valueOf(row.get("size")));
        String ossKey = strVal(row.get("oss_key"));
        ShlxFileStorage.Stored stored = storage.store(ossKey, body, declaredSize);
        if (stored.size() != declaredSize) {
            storage.delete(ossKey);
            throw new ServiceException("文件大小与申请不一致（声明 " + declaredSize + " 字节，实际 " + stored.size() + " 字节）", 40002);
        }
        if (declaredSha256 != null && !declaredSha256.isBlank() && !stored.sha256().equalsIgnoreCase(declaredSha256.trim())) {
            storage.delete(ossKey);
            throw new ServiceException("文件校验和不一致", 40002);
        }
        jdbc.update("update slx_file set sha256 = ?, update_time = ? where id = ?", stored.sha256(), now(), fileId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("fileId", String.valueOf(fileId));
        out.put("size", stored.size());
        out.put("sha256", stored.sha256());
        return out;
    }

    public void getContent(String idRaw, Long expires, String sig, String wm, jakarta.servlet.http.HttpServletResponse response) {
        long fileId = parseId(idRaw, "id");
        String tenant = currentTenant();
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_file where tenant_id = ? and id = ? limit 1", tenant, fileId);
        if (rows.isEmpty()) {
            throw new ServiceException("文件不存在", 40401);
        }
        Map<String, Object> row = rows.get(0);
        String ossKey = strVal(row.get("oss_key"));
        if (row.get("sha256") == null || !storage.exists(ossKey)) {
            throw new ServiceException("文件尚未上传完成", 40002);
        }
        boolean isPrivate = intVal(row.get("is_private")) != null && intVal(row.get("is_private")) == 1;
        if (isPrivate && !storage.verify(String.valueOf(fileId), "GET", expires, sig)) {
            throw new ServiceException("预览地址无效或已过期", 40301);
        }
        String mime = strVal(row.get("mime"));
        byte[] bytes = storage.readAll(ossKey);
        if (wm != null && !wm.isBlank()) {
            bytes = storage.watermarkIfImage(bytes, mime, wm);
        }
        writeFile(response, bytes, mime, strVal(row.get("file_name")), isPrivate);
    }

    public static void writeFile(jakarta.servlet.http.HttpServletResponse response, byte[] bytes, String mime,
                                 String fileName, boolean isPrivate) {
        try {
            response.setContentType(mime == null ? "application/octet-stream" : mime);
            response.setContentLength(bytes.length);
            response.setHeader("Cache-Control", isPrivate ? "no-store" : "public, max-age=300");
            String name = fileName == null ? "file" : fileName;
            String encoded = java.net.URLEncoder.encode(name, java.nio.charset.StandardCharsets.UTF_8).replace("+", "%20");
            response.setHeader("Content-Disposition", "inline; filename*=UTF-8''" + encoded);
            response.getOutputStream().write(bytes);
            response.getOutputStream().flush();
        } catch (java.io.IOException e) {
            throw new ServiceException("文件响应写出失败", 500);
        }
    }

    // ---------------------------------------------------------------- 工具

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

    private static Long optLong(Map<String, Object> body, String key) {
        Object raw = body.get(key);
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
}