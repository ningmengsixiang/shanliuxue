package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.redis.utils.RedisUtils;
import org.dromara.shlxapp.support.AppView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * App 汇款（凭证模式）服务（API-APP-REMIT-001..004）。
 *
 * <p>x-access=student_realname：须为已实名学生（身份非老师 + cert_status=APPROVED，未实名 40312）；
 * 无启用默认收款账户（status=active AND is_default=1）时汇款概览返回 40401，App 隐藏入口。
 * 仅线下转账后提交凭证，不做 App 内扣款；金额达到 sys_config.remittance_recheck_threshold（默认 50000）
 * 标记 recheck_required=1 进入双人复核。</p>
 */
@Service
@RequiredArgsConstructor
public class AppRemittanceService {

    private static final String TENANT = "000000";
    private static final ZoneOffset CN = ZoneOffset.ofHours(8);
    private static final String IDEM_PREFIX = "shlx:app:remit:idem:";
    private static final BigDecimal DEFAULT_RECHECK_THRESHOLD = new BigDecimal("50000");
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999.99");

    private final JdbcTemplate jdbc;
    private final AppFileUrlResolver fileUrlResolver;

    /** API-APP-REMIT-001：汇款指引/收款账户（已实名学生；无启用默认收款账户 → 40401）。 */
    public Map<String, Object> overview(long userId) {
        requireRealnameStudent(userId);
        Map<String, Object> account = requireDefaultAccount();
        Map<String, Object> card = new LinkedHashMap<>();
        card.put("accountName", AppView.str(account.get("payee_name")));
        card.put("bankName", AppView.str(account.get("bank_name")));
        card.put("accountNoMasked", AppView.str(account.get("bank_account_mask")));
        String currency = AppView.str(account.get("currency"));
        if (currency != null) {
            card.put("currency", currency);
        }
        card.put("note", AppView.str(account.get("remark_required")));

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("enabled", true);
        out.put("account", card);
        out.put("commonPayers", commonPayers(userId));
        out.put("instructions", instructions(account));
        return out;
    }

    /** API-APP-REMIT-002：提交汇款凭证（Idempotency-Key 24h 幂等；≥5 万进入双人复核）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> create(long userId, String idempotencyKey, Map<String, Object> body) {
        requireRealnameStudent(userId);
        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.trim().length() > 128) {
            throw new ServiceException("缺少幂等键 Idempotency-Key", 400);
        }
        requireDefaultAccount();
        String key = idempotencyKey.trim();
        String cacheKey = IDEM_PREFIX + userId + ":" + key;
        Object cached = RedisUtils.getCacheObject(cacheKey);
        if (cached != null) {
            Long hitId = AppView.longVal(cached);
            if (hitId != null) {
                return recordView(loadOwned(userId, hitId));
            }
        }
        BigDecimal amount = parseAmount(body == null ? null : body.get("amount"));
        String currency = AppView.upper(body == null ? null : body.get("currency"));
        if (!"CNY".equals(currency)) {
            throw new ServiceException("币种仅支持 CNY", 400);
        }
        LocalDateTime remittedAt = parseRemittedAt(body == null ? null : body.get("remittedAt"));
        Long proofFileId = AppView.longVal(body == null ? null : body.get("proofFileId"));
        if (proofFileId == null) {
            throw new ServiceException("请上传汇款凭证", 400);
        }
        validateProofFile(userId, proofFileId);
        Object remarkRaw = body == null ? null : body.get("remark");
        String remark = remarkRaw == null ? null : String.valueOf(remarkRaw).trim();
        if (remark != null && remark.length() > 500) {
            throw new ServiceException("备注不超过 500 字", 400);
        }

        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
        boolean recheck = amount.compareTo(recheckThreshold()) >= 0;
        long recordId = IdWorker.getId();
        jdbc.update("""
                insert into slx_remittance_record (id, tenant_id, user_id, amount, currency, remit_time, proof_file_id,
                    status, reject_reason, recheck_required, review_round, sla_due_at, submitted_at,
                    create_dept, create_by, create_time, update_by, update_time)
                values (?, ?, ?, ?, ?, ?, ?, 'pending', null, ?, 0, ?, ?, null, ?, ?, ?, ?)
                """,
            recordId, TENANT, userId, amount, currency, remittedAt, proofFileId,
            recheck ? 1 : 0, now.plusHours(24), now, userId, now, userId, now);
        RedisUtils.setCacheObject(cacheKey, String.valueOf(recordId), Duration.ofHours(24));
        return recordView(loadOwned(userId, recordId));
    }

    /** API-APP-REMIT-003：我的汇款记录（游标分页，可按 range 过滤）。 */
    public Map<String, Object> list(long userId, String range, String cursorRaw, String limitRaw) {
        requireRealnameStudent(userId);
        int limit = parseLimit(limitRaw);
        int offset = parseCursor(cursorRaw);
        LocalDateTime since = parseRange(range);
        StringBuilder where = new StringBuilder(" where tenant_id = ? and user_id = ? ");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        args.add(userId);
        if (since != null) {
            where.append(" and submitted_at >= ? ");
            args.add(since);
        }
        List<Object> pageArgs = new ArrayList<>(args);
        pageArgs.add(limit + 1);
        pageArgs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_remittance_record" + where + " order by submitted_at desc, id desc limit ? offset ?",
            pageArgs.toArray());
        boolean hasMore = rows.size() > limit;
        List<Map<String, Object>> items = new ArrayList<>();
        for (int i = 0; i < Math.min(rows.size(), limit); i++) {
            items.add(recordView(rows.get(i)));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("nextCursor", hasMore ? String.valueOf(offset + limit) : null);
        out.put("hasMore", hasMore);
        return out;
    }

    /** API-APP-REMIT-004：汇款记录详情（仅本人；状态/驳回原因/凭证短时 URL）。 */
    public Map<String, Object> detail(long userId, String recordIdRaw) {
        requireRealnameStudent(userId);
        Long recordId = AppView.longVal(recordIdRaw);
        if (recordId == null) {
            throw new ServiceException("汇款记录不存在", 404);
        }
        return recordView(loadOwned(userId, recordId));
    }

    // ---------------------------------------------------------------- 内部

    private Map<String, Object> loadOwned(long userId, long recordId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_remittance_record where tenant_id = ? and id = ? and user_id = ? limit 1",
            TENANT, recordId, userId);
        if (rows.isEmpty()) {
            throw new ServiceException("汇款记录不存在", 404);
        }
        return rows.get(0);
    }

    private Map<String, Object> recordView(Map<String, Object> row) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("recordId", String.valueOf(AppView.longVal(row.get("id"))));
        Map<String, Object> money = new LinkedHashMap<>();
        BigDecimal amount = decimal(row.get("amount"));
        money.put("amount", amount.setScale(2, RoundingMode.HALF_UP).toPlainString());
        money.put("currency", AppView.str(row.get("currency")) == null ? "CNY" : AppView.str(row.get("currency")));
        out.put("amount", money);
        out.put("remittedAt", AppView.iso(row.get("remit_time")));
        out.put("submittedAt", AppView.iso(row.get("submitted_at") != null ? row.get("submitted_at") : row.get("create_time")));
        out.put("status", appStatus(row.get("status")));
        out.put("rejectReason", AppView.str(row.get("reject_reason")));
        out.put("proofFileUrl", fileUrlResolver.url(row.get("proof_file_id"), true));
        return out;
    }

    private static String appStatus(Object raw) {
        String s = raw == null ? "" : String.valueOf(raw).trim().toLowerCase();
        return switch (s) {
            case "confirmed", "success" -> "SUCCESS";
            case "rejected" -> "REJECTED";
            default -> "PENDING";
        };
    }

    private Map<String, Object> requireDefaultAccount() {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_remittance_account where tenant_id = ? and status = 'active' and is_default = 1 "
                + "order by sort asc, id asc limit 1", TENANT);
        if (rows.isEmpty()) {
            throw new ServiceException("未配置启用的收款账户", 40401);
        }
        return rows.get(0);
    }

    private List<Map<String, Object>> commonPayers(long userId) {
        List<Map<String, Object>> out = new ArrayList<>();
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select amount, currency, remit_time from slx_remittance_record where tenant_id = ? and user_id = ? "
                + "order by submitted_at desc, id desc limit 3", TENANT, userId);
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("amount", decimal(row.get("amount")).setScale(2, RoundingMode.HALF_UP).toPlainString());
            item.put("currency", AppView.str(row.get("currency")));
            item.put("lastRemittedAt", AppView.iso(row.get("remit_time")));
            out.add(item);
        }
        return out;
    }

    private static String instructions(Map<String, Object> account) {
        StringBuilder sb = new StringBuilder();
        sb.append("请通过银行柜台或手机银行向以下账户线下汇款：")
            .append(AppView.str(account.get("payee_name"))).append("（")
            .append(AppView.str(account.get("bank_name"))).append("，账号 ")
            .append(AppView.str(account.get("bank_account_mask"))).append("）。");
        String note = AppView.str(account.get("remark_required"));
        if (note != null && !note.isBlank()) {
            sb.append("汇款备注：").append(note).append("。");
        }
        sb.append("汇款完成后在 App 上传汇款凭证并填写金额与汇款时间；单笔满 5 万元将进入双人复核，审核时效 1 个工作日。App 不代扣款。");
        return sb.toString();
    }

    private static BigDecimal parseAmount(Object raw) {
        if (raw == null) {
            throw new ServiceException("请填写汇款金额", 400);
        }
        String text = String.valueOf(raw).trim();
        if (!text.matches("^\\d{1,10}(\\.\\d{1,2})?$")) {
            throw new ServiceException("汇款金额格式不正确（最多两位小数）", 400);
        }
        BigDecimal amount = new BigDecimal(text);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceException("汇款金额须大于 0", 400);
        }
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            throw new ServiceException("汇款金额超出上限", 400);
        }
        return amount.setScale(2, RoundingMode.UNNECESSARY);
    }

    private static LocalDateTime parseRemittedAt(Object raw) {
        if (raw == null) {
            throw new ServiceException("请填写汇款时间", 400);
        }
        String text = String.valueOf(raw).trim();
        if (text.isEmpty()) {
            throw new ServiceException("请填写汇款时间", 400);
        }
        try {
            OffsetDateTime odt = OffsetDateTime.parse(text);
            LocalDateTime local = odt.atZoneSameInstant(ZoneId.of("Asia/Shanghai")).toLocalDateTime();
            if (local.isAfter(LocalDateTime.now().plusMinutes(10))) {
                throw new ServiceException("汇款时间不能晚于当前时间", 400);
            }
            return local;
        } catch (DateTimeParseException e) {
            try {
                LocalDateTime ldt = LocalDateTime.parse(text);
                if (ldt.isAfter(LocalDateTime.now().plusMinutes(10))) {
                    throw new ServiceException("汇款时间不能晚于当前时间", 400);
                }
                return ldt;
            } catch (DateTimeParseException ex) {
                throw new ServiceException("汇款时间格式不正确", 400);
            }
        }
    }

    private void validateProofFile(long userId, long fileId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select id, biz_type, create_by, sha256, oss_key from slx_file where tenant_id = ? and id = ? limit 1",
            TENANT, fileId);
        if (rows.isEmpty()) {
            throw new ServiceException("汇款凭证文件不存在", 400);
        }
        Map<String, Object> row = rows.get(0);
        Long owner = AppView.longVal(row.get("create_by"));
        if (owner == null || owner != userId) {
            throw new ServiceException("汇款凭证文件不存在", 400);
        }
        if (!"REMITTANCE_PROOF".equalsIgnoreCase(AppView.str(row.get("biz_type")))) {
            throw new ServiceException("文件用途不是汇款凭证", 400);
        }
        String sha = AppView.str(row.get("sha256"));
        if (sha == null || sha.isBlank()) {
            throw new ServiceException("汇款凭证尚未上传完成", 400);
        }
    }

    /** 已实名学生门槛：未选学生身份/老师身份 40311；未通过实名认证 40312。 */
    private void requireRealnameStudent(long userId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select identity, status, cert_status from slx_app_user where tenant_id = ? and id = ?", TENANT, userId);
        if (rows.isEmpty()) {
            throw new ServiceException("用户不存在或已注销", 401);
        }
        Map<String, Object> user = rows.get(0);
        String identity = AppView.upper(user.get("identity"));
        if (identity == null || identity.isBlank() || "EDUCATOR".equals(identity)) {
            throw new ServiceException("请先选择学生身份", 40311);
        }
        if (!"APPROVED".equals(AppView.upper(user.get("cert_status")))) {
            throw new ServiceException("提交汇款凭证需先完成实名认证", 40312);
        }
    }

    private BigDecimal recheckThreshold() {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select config_value from sys_config where tenant_id = ? and config_key = 'remittance_recheck_threshold' limit 1",
            TENANT);
        if (rows.isEmpty()) {
            return DEFAULT_RECHECK_THRESHOLD;
        }
        try {
            return new BigDecimal(String.valueOf(rows.get(0).get("config_value")).trim());
        } catch (Exception e) {
            return DEFAULT_RECHECK_THRESHOLD;
        }
    }

    private static BigDecimal decimal(Object raw) {
        if (raw == null) {
            return BigDecimal.ZERO;
        }
        if (raw instanceof BigDecimal bd) {
            return bd;
        }
        try {
            return new BigDecimal(String.valueOf(raw));
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private static int parseLimit(String raw) {
        Integer n = AppView.intVal(raw);
        if (n == null || n <= 0) {
            return 20;
        }
        return Math.min(n, 50);
    }

    private static int parseCursor(String raw) {
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        Integer n = AppView.intVal(raw);
        if (n == null || n < 0) {
            throw new ServiceException("cursor 不合法", 400);
        }
        return n;
    }

    /** range：7d / 30d / 90d / 1y / all（缺省 all）。 */
    private static LocalDateTime parseRange(String range) {
        if (range == null || range.isBlank() || "all".equalsIgnoreCase(range.trim())) {
            return null;
        }
        String r = range.trim().toLowerCase();
        LocalDateTime now = LocalDateTime.now();
        return switch (r) {
            case "7d", "7" -> now.minusDays(7);
            case "30d", "30", "1m" -> now.minusDays(30);
            case "90d", "90", "3m" -> now.minusDays(90);
            case "1y", "365d", "12m" -> now.minusDays(365);
            default -> throw new ServiceException("range 不合法（7d/30d/90d/1y/all）", 400);
        };
    }
}