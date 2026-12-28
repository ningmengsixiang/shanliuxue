package org.dromara.system.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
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
 * 闪留学管理端-offer 墙审核服务（API-001-FIELDS-002 §8.1/8.2：
 * API-OFFER-LIST / API-OFFER-REVIEW）。
 *
 * <p>状态流转（设计建议）：pending → approved / rejected；approved → removed（发现造假下架）。
 * 每次审核结果写站内信通知老师。</p>
 */
@Service
@RequiredArgsConstructor
public class ShlxOfferService {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> STATUSES = Set.of("pending", "approved", "rejected", "removed");
    private static final ZoneOffset CN = ZoneOffset.ofHours(8);

    private final JdbcTemplate jdbc;

    /** API-OFFER-LIST：offer 墙审核列表。 */
    public TableDataInfo<Map<String, Object>> list(String status, String teacherId, String universityId,
                                                    Integer admissionYear, String keyword,
                                                    String submittedAtFrom, String submittedAtTo,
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
        StringBuilder where = new StringBuilder(" where o.tenant_id = ? ");
        List<Object> args = new ArrayList<>();
        args.add(tenant);
        if (status != null && !status.isBlank()) {
            String s = status.trim().toLowerCase(Locale.ROOT);
            if (!STATUSES.contains(s)) {
                throw new ServiceException("status 必须为 pending/approved/rejected/removed", 40001);
            }
            where.append(" and o.status = ? ");
            args.add(s);
        }
        if (teacherId != null && !teacherId.isBlank()) {
            where.append(" and o.teacher_id = ? ");
            args.add(parseLong(teacherId.trim(), "teacherId"));
        }
        if (universityId != null && !universityId.isBlank()) {
            where.append(" and o.university_id = ? ");
            args.add(parseLong(universityId.trim(), "universityId"));
        }
        if (admissionYear != null) {
            where.append(" and o.admission_year = ? ");
            args.add(admissionYear);
        }
        if (keyword != null && !keyword.isBlank()) {
            where.append(" and (tp.real_name like ? or o.university_name like ?) ");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
        }
        if (submittedAtFrom != null && !submittedAtFrom.isBlank()) {
            where.append(" and o.create_time >= ? ");
            args.add(parseDateTime(submittedAtFrom.trim(), "submittedAtFrom"));
        }
        if (submittedAtTo != null && !submittedAtTo.isBlank()) {
            where.append(" and o.create_time <= ? ");
            args.add(parseDateTime(submittedAtTo.trim(), "submittedAtTo"));
        }
        Integer total = jdbc.queryForObject(
            "select count(*) from slx_offer_wall_item o left join slx_teacher_profile tp on tp.user_id = o.teacher_id " + where,
            Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size);
        qargs.add((pageNum - 1) * size);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select o.*, tp.real_name as teacher_name from slx_offer_wall_item o "
                + "left join slx_teacher_profile tp on tp.user_id = o.teacher_id " + where
                + " order by o.create_time desc, o.id desc limit ? offset ?", qargs.toArray());
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(itemView(row));
        }
        return new TableDataInfo<>(items, total == null ? 0 : total);
    }

    /** API-OFFER-REVIEW：offer 墙通过 / 驳回 / 下架。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> review(long id, Map<String, Object> body) {
        String tenant = currentTenant();
        String action = body.get("action") == null ? null : String.valueOf(body.get("action")).trim().toLowerCase(Locale.ROOT);
        if (!Set.of("approve", "reject", "remove").contains(String.valueOf(action))) {
            throw new ServiceException("action 必须为 approve、reject 或 remove", 40001);
        }
        String rejectReason = body.get("rejectReason") == null ? null : String.valueOf(body.get("rejectReason")).trim();
        if ("reject".equals(action) || "remove".equals(action)) {
            if (rejectReason == null || rejectReason.isEmpty()) {
                throw new ServiceException("reject 或 remove 时必须填写 rejectReason", 40001);
            }
            if (rejectReason.length() > 255) {
                throw new ServiceException("rejectReason 不能超过 255 个字符", 40001);
            }
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_offer_wall_item where tenant_id = ? and id = ?", tenant, id);
        if (rows.isEmpty()) {
            throw new ServiceException("offer 条目不存在", 404);
        }
        Map<String, Object> row = rows.get(0);
        String current = row.get("status") == null ? "" : String.valueOf(row.get("status")).toLowerCase(Locale.ROOT);
        String newStatus;
        if ("approve".equals(action)) {
            if (!"pending".equals(current)) {
                throw new ServiceException("该 offer 条目已审核，不能重复审核", 40901);
            }
            newStatus = "approved";
            rejectReason = null;
        } else if ("reject".equals(action)) {
            if (!"pending".equals(current)) {
                throw new ServiceException("该 offer 条目已审核，不能重复审核", 40901);
            }
            newStatus = "rejected";
        } else {
            if (!"approved".equals(current)) {
                throw new ServiceException("仅已通过的 offer 条目可下架", 40902);
            }
            newStatus = "removed";
        }
        long reviewerId = LoginHelper.getUserId();
        LocalDateTime now = LocalDateTime.now();
        jdbc.update("""
                update slx_offer_wall_item set status = ?, reject_reason = ?, reviewer_id = ?, reviewed_at = now(3),
                    update_time = now(3)
                where tenant_id = ? and id = ?
                """, newStatus, rejectReason, reviewerId, tenant, id);
        Long teacherId = longVal(row.get("teacher_id"));
        String universityName = row.get("university_name") == null ? "院校" : String.valueOf(row.get("university_name"));
        if (teacherId != null) {
            if ("approved".equals(newStatus)) {
                sendMessage(tenant, teacherId, "OFFER_APPROVED", "offer 墙条目已通过", universityName,
                    "你提交的「" + universityName + "」offer 墙条目已通过审核，将展示在名师主页。", id);
            } else if ("rejected".equals(newStatus)) {
                sendMessage(tenant, teacherId, "OFFER_REJECTED", "offer 墙条目已驳回", universityName,
                    "驳回原因：" + rejectReason + "。请修改后重新提交。", id);
            } else {
                sendMessage(tenant, teacherId, "OFFER_REMOVED", "offer 墙条目已下架", universityName,
                    "下架原因：" + rejectReason + "。如有疑问请联系平台。", id);
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("offerId", String.valueOf(id));
        out.put("status", newStatus);
        out.put("reviewerId", String.valueOf(reviewerId));
        out.put("reviewedAt", iso(now));
        out.put("rejectReason", rejectReason);
        return out;
    }

    // ---------------------------------------------------------------- 内部

    private Map<String, Object> itemView(Map<String, Object> row) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("offerId", String.valueOf(longVal(row.get("id"))));
        item.put("teacherId", row.get("teacher_id") == null ? null : String.valueOf(row.get("teacher_id")));
        item.put("teacherName", row.get("teacher_name"));
        item.put("universityId", row.get("university_id") == null ? null : String.valueOf(row.get("university_id")));
        item.put("universityName", row.get("university_name"));
        Integer count = intVal(row.get("offer_count"));
        item.put("offerCount", count == null ? 1 : count);
        Integer year = intVal(row.get("admission_year"));
        item.put("admissionYear", year == null ? 0 : year);
        item.put("proofFileId", row.get("proof_file_id") == null ? null : String.valueOf(row.get("proof_file_id")));
        item.put("proofFileUrl", null);
        item.put("status", row.get("status") == null ? null : String.valueOf(row.get("status")).toLowerCase(Locale.ROOT));
        item.put("rejectReason", row.get("reject_reason"));
        item.put("reviewerId", row.get("reviewer_id") == null ? null : String.valueOf(row.get("reviewer_id")));
        item.put("reviewedAt", isoRow(row.get("reviewed_at")));
        item.put("createdAt", isoRow(row.get("create_time")));
        return item;
    }

    private void sendMessage(String tenant, long userId, String templateCode, String title, String subTitle,
                             String content, long bizId) {
        jdbc.update("""
                insert into slx_message_record (id, tenant_id, user_id, template_code, category, title, sub_title,
                    content, biz_type, biz_id, is_read, create_time, update_time)
                values (?, ?, ?, ?, 'SYSTEM', ?, ?, ?, 'OFFER_WALL', ?, 0, now(3), now(3))
                """,
            IdWorker.getId(), tenant, userId, templateCode, title, subTitle, content, bizId);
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