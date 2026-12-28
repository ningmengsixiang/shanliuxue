package org.dromara.system.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.tenant.helper.TenantHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 闪留学管理端-学生实名审核服务（API-001-FIELDS-002 §7.1/7.2/7.3：
 * API-STUDENT-CERT-LIST / API-STUDENT-CERT-GET / API-STUDENT-CERT-REVIEW）。
 *
 * <p>审核通过/驳回同步 slx_app_user.cert_status，并写入站内信（slx_message_record）；
 * 完整姓名/证件号属敏感字段，未携带 X-Sensitive-Token 时只返回掩码（本实现不返回明文）。</p>
 */
@Service
@RequiredArgsConstructor
public class ShlxStudentCertService {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> STATUSES = Set.of("pending", "approved", "rejected");
    private static final ZoneOffset CN = ZoneOffset.ofHours(8);

    private final JdbcTemplate jdbc;

    /** API-STUDENT-CERT-LIST：学生实名审核列表（status/userId/keyword/submittedAtFrom/To/rejectCode 过滤）。 */
    public TableDataInfo<Map<String, Object>> list(String status, String userId, String keyword,
                                                    String submittedAtFrom, String submittedAtTo, String rejectCode,
                                                    Integer page, Integer pageSize) {
        String tenant = currentTenant();
        int pageNum = page == null ? 1 : page;
        if (pageNum < 1) {
            throw new ServiceException("page 必须 >= 1", 40001);
        }
        int size = pageSize == null ? DEFAULT_PAGE_SIZE : pageSize;
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new ServiceException("pageSize 必须在 1-100 之间", 40001);
        }
        StringBuilder where = new StringBuilder(" where c.tenant_id = ? ");
        List<Object> args = new ArrayList<>();
        args.add(tenant);
        if (status != null && !status.isBlank()) {
            String s = status.trim().toLowerCase(Locale.ROOT);
            if (!STATUSES.contains(s)) {
                throw new ServiceException("status 必须为 pending/approved/rejected", 40001);
            }
            where.append(" and c.status = ? ");
            args.add(s);
        }
        if (userId != null && !userId.isBlank()) {
            where.append(" and c.user_id = ? ");
            args.add(parseLong(userId.trim(), "userId"));
        }
        if (keyword != null && !keyword.isBlank()) {
            where.append(" and (u.nickname like ? or c.real_name like ?) ");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
        }
        if (submittedAtFrom != null && !submittedAtFrom.isBlank()) {
            where.append(" and c.create_time >= ? ");
            args.add(parseDateTime(submittedAtFrom.trim(), "submittedAtFrom"));
        }
        if (submittedAtTo != null && !submittedAtTo.isBlank()) {
            where.append(" and c.create_time <= ? ");
            args.add(parseDateTime(submittedAtTo.trim(), "submittedAtTo"));
        }
        if (rejectCode != null && !rejectCode.isBlank()) {
            where.append(" and c.reject_code = ? ");
            args.add(rejectCode.trim());
        }
        Integer total = jdbc.queryForObject(
            "select count(*) from slx_student_certification c left join slx_app_user u on u.id = c.user_id " + where,
            Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size);
        qargs.add((pageNum - 1) * size);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select c.*, u.nickname as user_nickname from slx_student_certification c "
                + "left join slx_app_user u on u.id = c.user_id " + where
                + " order by c.create_time desc, c.id desc limit ? offset ?", qargs.toArray());
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(itemView(row));
        }
        return new TableDataInfo<>(items, total == null ? 0 : total);
    }

    /** API-STUDENT-CERT-GET：学生实名详情（未携带敏感令牌时只回掩码，不含完整姓名/证件号与影像 URL）。 */
    public Map<String, Object> detail(long id) {
        Map<String, Object> row = requireRow(id);
        Map<String, Object> out = new LinkedHashMap<>(itemView(row));
        out.put("realName", null);
        out.put("idNo", null);
        out.put("idValidFrom", null);
        out.put("idValidUntil", null);
        out.put("idFrontFileId", row.get("id_front_file_id") == null ? null : String.valueOf(row.get("id_front_file_id")));
        out.put("idBackFileId", row.get("id_back_file_id") == null ? null : String.valueOf(row.get("id_back_file_id")));
        out.put("idFrontUrl", null);
        out.put("idBackUrl", null);
        out.put("ocrResultJson", parseOcrJson(row.get("ocr_result_json")));
        out.put("reviewerName", reviewerName(row.get("reviewer_id")));
        return out;
    }

    /** API-STUDENT-CERT-REVIEW：学生实名通过或驳回（仅 pending 可审；同步 app_user.cert_status 并写站内信）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> review(long id, Map<String, Object> body) {
        String tenant = currentTenant();
        String action = str(body.get("action"));
        action = action == null ? null : action.trim().toUpperCase(Locale.ROOT);
        if (!"APPROVE".equals(action) && !"REJECT".equals(action)) {
            throw new ServiceException("action 必须为 approve 或 reject", 40001);
        }
        String rejectCode = null;
        String rejectReason = null;
        if ("REJECT".equals(action)) {
            rejectCode = body.get("rejectCode") == null ? null : String.valueOf(body.get("rejectCode")).trim();
            rejectReason = body.get("rejectReason") == null ? null : String.valueOf(body.get("rejectReason")).trim();
            if (rejectCode == null || rejectCode.isEmpty()) {
                throw new ServiceException("驳回时必须填写驳回原因编码 rejectCode", 40001);
            }
            if (rejectReason == null || rejectReason.isEmpty()) {
                throw new ServiceException("驳回时必须填写驳回说明 rejectReason", 40001);
            }
            if (rejectCode.length() > 50) {
                throw new ServiceException("rejectCode 不能超过 50 个字符", 40001);
            }
            if (rejectReason.length() >255) {
                throw new ServiceException("rejectReason 不能超过 255 个字符", 40001);
            }
        }
        Map<String, Object> row = requireRow(id);
        String current = str(row.get("status"));
        if (!"pending".equalsIgnoreCase(current)) {
            throw new ServiceException("该实名认证已审核，不能重复审核", 40901);
        }
        long reviewerId = LoginHelper.getUserId();
        Long userId = longVal(row.get("user_id"));
        String newStatus = "APPROVE".equals(action) ? "approved" : "rejected";
        LocalDateTime now = LocalDateTime.now();
        jdbc.update("""
                update slx_student_certification set status = ?, reject_code = ?, reject_reason = ?, reviewer_id = ?,
                    reviewed_at = now(3), update_time = now(3)
                where tenant_id = ? and id = ?
                """, newStatus, rejectCode, rejectReason, reviewerId, tenant, id);
        if (userId != null) {
            jdbc.update("update slx_app_user set cert_status = ?, update_time = now(3) where tenant_id = ? and id = ?",
                newStatus, tenant, userId);
            if ("approved".equals(newStatus)) {
                sendMessage(tenant, userId, "CERT_APPROVED", "实名认证已通过",
                    "学生实名认证已通过，现在可以预约名师咨询。", "STUDENT_CERT", id);
            } else {
                sendMessage(tenant, userId, "CERT_REJECTED", "实名认证已驳回",
                    "驳回原因：" + rejectReason + "。请修改后重新提交。", "STUDENT_CERT", id);
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("certId", String.valueOf(id));
        out.put("status", newStatus);
        out.put("reviewedAt", iso(now));
        out.put("reviewerId", String.valueOf(reviewerId));
        out.put("rejectCode", rejectCode);
        out.put("rejectReason", rejectReason);
        out.put("userCertStatus", newStatus);
        return out;
    }

    // ---------------------------------------------------------------- 内部

    private Map<String, Object> requireRow(long id) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select c.*, u.nickname as user_nickname from slx_student_certification c "
                + "left join slx_app_user u on u.id = c.user_id where c.tenant_id = ? and c.id = ? limit 1",
            currentTenant(), id);
        if (rows.isEmpty()) {
            throw new ServiceException("学生实名认证不存在", 404);
        }
        return rows.get(0);
    }

    private Map<String, Object> itemView(Map<String, Object> row) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("certId", String.valueOf(longVal(row.get("id"))));
        item.put("userId", row.get("user_id") == null ? null : String.valueOf(row.get("user_id")));
        item.put("userNickname", row.get("user_nickname"));
        item.put("userAvatarUrl", null);
        item.put("realNameMasked", maskName(str(row.get("real_name"))));
        item.put("idNoMasked", row.get("id_no_mask"));
        item.put("status", str(row.get("status")));
        Integer attempt = intVal(row.get("attempt_no"));
        item.put("attemptNo", attempt == null ? 1 : attempt);
        item.put("submittedAt", isoRow(row.get("create_time")));
        item.put("reviewedAt", isoRow(row.get("reviewed_at")));
        item.put("rejectCode", row.get("reject_code"));
        item.put("rejectReason", row.get("reject_reason"));
        item.put("reviewerId", row.get("reviewer_id") == null ? null : String.valueOf(row.get("reviewer_id")));
        return item;
    }

    private void sendMessage(String tenant, long userId, String templateCode, String title, String content,
                             String bizType, long bizId) {
        jdbc.update("""
                insert into slx_message_record (id, tenant_id, user_id, template_code, category, title, sub_title,
                    content, biz_type, biz_id, is_read, create_time, update_time)
                values (?, ?, ?, ?, 'SYSTEM', ?, ?, ?, ?, ?, 0, now(3), now(3))
                """,
            IdWorker.getId(), tenant, userId, templateCode, title, "学生实名认证", content, bizType, bizId);
    }

    private String reviewerName(Object reviewerIdObj) {
        Long reviewerId = longVal(reviewerIdObj);
        if (reviewerId == null) {
            return null;
        }
        List<String> names = jdbc.queryForList("select nick_name from sys_user where user_id = ?", String.class, reviewerId);
        return names.isEmpty() ? null : names.get(0);
    }

    private Object parseOcrJson(Object raw) {
        if (raw == null) {
            return null;
        }
        try {
            return JsonUtils.parseMap(String.valueOf(raw));
        } catch (Exception e) {
            return null;
        }
    }

    private static String currentTenant() {
        String tenant = TenantHelper.getTenantId();
        return tenant == null || tenant.isBlank() ? "000000" : tenant;
    }

    private static long parseLong(String raw, String field) {
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException e) {
            throw new ServiceException(field + " 必须为数字字符串", 40001);
        }
    }

    private static LocalDateTime parseDateTime(String raw, String field) {
        try {
            return OffsetDateTime.parse(raw).toLocalDateTime();
        } catch (Exception ignored) {
            // try local
        }
        try {
            return LocalDateTime.parse(raw);
        } catch (Exception e) {
            throw new ServiceException(field + " 时间格式不正确", 40001);
        }
    }

    private static String isoRow(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDateTime ldt) {
            return iso(ldt);
        }
        if (value instanceof java.sql.Timestamp ts) {
            return iso(ts.toLocalDateTime());
        }
        return String.valueOf(value);
    }

    private static String iso(LocalDateTime value) {
        return value.atOffset(CN).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    private static String maskName(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        String t = name.trim();
        if (t.length() == 1) {
            return "*";
        }
        return t.charAt(0) + "*".repeat(t.length() - 1);
    }

    private static String str(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private static Long longVal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number n) {
            return n.longValue();
        }
        try {
            return Long.valueOf(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Integer intVal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number n) {
            return n.intValue();
        }
        try {
            return Integer.valueOf(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}