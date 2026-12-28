package org.dromara.system.service;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.satoken.utils.LoginHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.dromara.system.service.ShlxContentSupport.*;

/**
 * 闪留学管理端：看板（API-DASHBOARD-TODOS/OVERVIEW/FUNNEL）与用户管理
 * （API-USER-LIST/GET/STATUS-UPDATE/LOGS-LIST/CANCELLATION-LIST）。
 */
@Service
@RequiredArgsConstructor
public class ShlxAdminUserService {

    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final JdbcTemplate jdbc;

    // ================================================================ Dashboard

    /** API-DASHBOARD-TODOS：角色化待办汇总（只返回 count>0 的卡片）。 */
    public Map<String, Object> todos() {
        String t = currentTenant();
        List<Map<String, Object>> items = new ArrayList<>();
        int certPending = count("select count(*) from slx_student_certification where tenant_id=? and status='pending'", t)
            + count("select count(*) from slx_teacher_certification where tenant_id=? and status='pending'", t);
        addTodo(items, certPending, "pending_certifications", "待审核认证", "/shlx/certifications/students", Map.of("status", "pending"));
        int reports = count("select count(*) from slx_report where tenant_id=? and status='pending'", t);
        addTodo(items, reports, "pending_reports", "待处理举报", "/shlx/reports", Map.of("status", "pending"));
        int appeals = count("select count(*) from slx_appeal where tenant_id=? and status='pending'", t);
        addTodo(items, appeals, "pending_appeals", "待审核申诉", "/shlx/appeals", Map.of("status", "pending"));
        int overdue = count("select count(*) from slx_appointment where tenant_id=? and status='pending' and response_due_at is not null and response_due_at < now()", t);
        addTodo(items, overdue, "overdue_appointments", "超时未响应预约", "/shlx/appointments", Map.of("overdue", "true"));
        int remit = count("select count(*) from slx_remittance_record where tenant_id=? and status in ('pending','pending_recheck')", t);
        addTodo(items, remit, "pending_remittances", "待确认汇款", "/shlx/remittances", Map.of("status", "pending"));
        int ship = count("select count(*) from slx_order where tenant_id=? and status='pending_shipment' and paid_at is not null and paid_at < date_sub(now(), interval 48 hour)", t);
        addTodo(items, ship, "shipment_exceptions", "发货异常订单", "/shlx/orders", Map.of("shipmentException", "true"));
        int approvals = count("select count(*) from slx_approval where tenant_id=? and status='pending'", t);
        addTodo(items, approvals, "pending_approvals", "待我审批", "/shlx/approvals", Map.of("status", "pending"));
        // 疑似违规内容：动态/帖子审核中
        int suspect = 0;
        try {
            suspect = count("select count(*) from slx_post where tenant_id=? and status in ('pending_review','pending')", t);
        } catch (Exception ignored) {
        }
        addTodo(items, suspect, "suspected_content", "疑似违规内容", "/shlx/posts", Map.of("status", "pending_review"));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("generatedAt", iso(now()));
        return out;
    }

    private void addTodo(List<Map<String, Object>> items, int count, String key, String label, String path, Map<String, String> query) {
        if (count <= 0) {
            return;
        }
        Map<String, Object> it = new LinkedHashMap<>();
        it.put("key", key);
        it.put("label", label);
        it.put("count", count);
        it.put("targetPath", path);
        it.put("query", query);
        items.add(it);
    }

    /** API-DASHBOARD-OVERVIEW：概览指标。 */
    public Map<String, Object> overview() {
        String t = currentTenant();
        LocalDate today = LocalDate.now();
        LocalDateTime dayStart = today.atStartOfDay();
        int todayNewUsers = count("select count(*) from slx_app_user where tenant_id=? and create_time >= ?", t, dayStart);
        int todayAppointments = count("select count(*) from slx_appointment where tenant_id=? and submitted_at >= ?", t, dayStart);
        int todayOrders = count("select count(*) from slx_order where tenant_id=? and create_time >= ?", t, dayStart);
        int pendingRemit = count("select count(*) from slx_remittance_record where tenant_id=? and status in ('pending','pending_recheck')", t);
        int todoTotal = 0;
        for (Object it : (List<?>) todos().get("items")) {
            todoTotal += (Integer) ((Map<?, ?>) it).get("count");
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("todayNewUsers", todayNewUsers);
        out.put("todayAppointments", todayAppointments);
        out.put("todayOrders", todayOrders);
        out.put("pendingTodoTotal", todoTotal);
        out.put("pendingRemittanceCount", pendingRemit);
        out.put("announcement", null);
        out.put("generatedAt", iso(now()));
        return out;
    }

    /** API-DASHBOARD-FUNNEL：转化漏斗（固定 6 阶段）。 */
    public Map<String, Object> funnel(String dateFromRaw, String dateToRaw, String identity) {
        String t = currentTenant();
        LocalDateTime dateTo = parseDateTime(dateToRaw, "dateTo");
        LocalDateTime dateFrom = parseDateTime(dateFromRaw, "dateFrom");
        if (dateTo == null) {
            dateTo = LocalDateTime.now();
        }
        if (dateFrom == null) {
            dateFrom = dateTo.minusDays(7);
        }
        if (dateFrom.isAfter(dateTo)) {
            throw new ServiceException("dateFrom 不能晚于 dateTo", 40001);
        }
        String ident = identity == null || identity.isBlank() ? null : identity.trim().toLowerCase(Locale.ROOT);
        String idFilter = ident == null ? "" : " and u.identity = ?";
        List<Object> a = new ArrayList<>();
        a.add(t);
        a.add(dateFrom);
        a.add(dateTo);
        if (ident != null) {
            a.add(ident);
        }
        int rateCompleted = safeCount("select count(*) from slx_rate_test_record r join slx_app_user u on u.id=r.user_id where r.tenant_id=? and r.create_time >= ? and r.create_time <= ?" + idFilter, a);
        int reportViewed = safeCount("select count(*) from slx_rate_test_record r join slx_app_user u on u.id=r.user_id where r.tenant_id=? and r.create_time >= ? and r.create_time <= ? and r.report_viewed = 1" + idFilter, a);
        int teacherViewed = 0;
        List<Object> b = new ArrayList<>();
        b.add(t);
        b.add(dateFrom);
        b.add(dateTo);
        if (ident != null) {
            b.add(ident);
        }
        int apptSubmitted = safeCount("select count(*) from slx_appointment p join slx_app_user u on u.id=p.student_id where p.tenant_id=? and p.submitted_at >= ? and p.submitted_at <= ?" + (ident == null ? "" : " and u.identity = ?"), b);
        int teacherResponded = safeCount("select count(*) from slx_appointment p join slx_app_user u on u.id=p.student_id where p.tenant_id=? and p.submitted_at >= ? and p.submitted_at <= ? and p.first_response_at is not null" + (ident == null ? "" : " and u.identity = ?"), b);
        int completed = safeCount("select count(*) from slx_appointment p join slx_app_user u on u.id=p.student_id where p.tenant_id=? and p.submitted_at >= ? and p.submitted_at <= ? and p.status = 'completed'" + (ident == null ? "" : " and u.identity = ?"), b);
        int[] counts = {rateCompleted, reportViewed, teacherViewed, apptSubmitted, teacherResponded, completed};
        String[][] meta = {
            {"rate_test_completed", "完成录取率测试"}, {"report_viewed", "查看测试报告"},
            {"teacher_profile_viewed", "查看名师主页"}, {"appointment_submitted", "提交预约"},
            {"teacher_responded", "老师响应"}, {"completed", "完成咨询"}
        };
        List<Map<String, Object>> stages = new ArrayList<>();
        Integer prev = null;
        for (int i = 0; i < meta.length; i++) {
            Map<String, Object> st = new LinkedHashMap<>();
            st.put("key", meta[i][0]);
            st.put("label", meta[i][1]);
            st.put("count", counts[i]);
            if (prev == null) {
                st.put("conversionFromPrevious", null);
            } else {
                st.put("conversionFromPrevious", prev == 0 ? 0.0 : Math.round((counts[i] * 10000.0 / prev)) / 10000.0);
            }
            stages.add(st);
            prev = counts[i];
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("dateFrom", iso(dateFrom));
        out.put("dateTo", iso(dateTo));
        out.put("identity", ident);
        out.put("stages", stages);
        return out;
    }

    // ================================================================ Users

    /** API-USER-LIST：用户列表（筛选、搜索、分页）。 */
    public TableDataInfo<Map<String, Object>> users(String userId, String nickname, String phone, String identity,
                                                    String certStatus, String status, String registerChannel,
                                                    String createdAtFrom, String createdAtTo, String sortBy, String sortOrder,
                                                    Integer page, Integer pageSize) {
        String t = currentTenant();
        StringBuilder where = new StringBuilder(" where u.tenant_id = ? ");
        List<Object> args = new ArrayList<>();
        args.add(t);
        if (userId != null && !userId.isBlank()) {
            where.append(" and u.id = ? ");
            args.add(parseId(userId, "userId"));
        }
        if (nickname != null && !nickname.isBlank()) {
            where.append(" and u.nickname like ? ");
            args.add("%" + nickname.trim() + "%");
        }
        if (phone != null && !phone.isBlank()) {
            where.append(" and u.phone_mask like ? ");
            String p = phone.trim();
            args.add("%" + (p.length() >= 4 ? p.substring(p.length() - 4) : p) + "%");
        }
        if (identity != null && !identity.isBlank()) {
            where.append(" and u.identity = ? ");
            args.add(identity.trim());
        }
        if (certStatus != null && !certStatus.isBlank()) {
            where.append(" and u.cert_status = ? ");
            args.add(certStatus.trim());
        }
        if (status != null && !status.isBlank()) {
            where.append(" and u.status = ? ");
            args.add(status.trim());
        }
        if (registerChannel != null && !registerChannel.isBlank()) {
            where.append(" and u.register_channel = ? ");
            args.add(registerChannel.trim());
        }
        LocalDateTime from = parseDateTime(createdAtFrom, "createdAtFrom");
        LocalDateTime to = parseDateTime(createdAtTo, "createdAtTo");
        if (from != null) {
            where.append(" and u.create_time >= ? ");
            args.add(from);
        }
        if (to != null) {
            where.append(" and u.create_time <= ? ");
            args.add(to);
        }
        int p = pageNum(page);
        int size = pageSize(pageSize);
        Long total = jdbc.queryForObject("select count(*) from slx_app_user u " + where, Long.class, args.toArray());
        String order = " order by u.create_time desc, u.id desc ";
        String sort = sortBy == null ? "" : sortBy.trim();
        boolean asc = "asc".equalsIgnoreCase(sortOrder);
        if ("lastLoginAt".equals(sort)) {
            order = " order by u.last_login_at " + (asc ? "asc" : "desc") + ", u.id desc ";
        } else if ("pointsBalance".equals(sort)) {
            order = " order by u.points_balance " + (asc ? "asc" : "desc") + ", u.id desc ";
        } else if ("createdAt".equals(sort)) {
            order = " order by u.create_time " + (asc ? "asc" : "desc") + ", u.id desc ";
        }
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size);
        qargs.add((p - 1) * size);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select u.* from slx_app_user u " + where + order + " limit ? offset ?", qargs.toArray());
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            out.add(userListItem(r));
        }
        return new TableDataInfo<>(out, total == null ? 0 : total);
    }

    private Map<String, Object> userListItem(Map<String, Object> r) {
        Map<String, Object> it = new LinkedHashMap<>();
        it.put("userId", String.valueOf(r.get("id")));
        it.put("nickname", strVal(r.get("nickname")));
        it.put("avatarUrl", null);
        it.put("phoneMasked", strVal(r.get("phone_mask")));
        it.put("identity", strVal(r.get("identity")));
        it.put("certStatus", strVal(r.get("cert_status")));
        it.put("pointsBalance", intVal(r.get("points_balance")));
        it.put("registerChannel", strVal(r.get("register_channel")));
        it.put("status", strVal(r.get("status")));
        it.put("mutedUntil", isoRow(r.get("muted_until")));
        it.put("bannedUntil", isoRow(r.get("banned_until")));
        it.put("lastLoginAt", isoRow(r.get("last_login_at")));
        it.put("createdAt", isoRow(r.get("create_time")));
        return it;
    }

    /** API-USER-GET：用户详情 360。 */
    public Map<String, Object> userDetail(String userIdRaw) {
        String t = currentTenant();
        long uid = parseId(userIdRaw, "id");
        List<Map<String, Object>> rows = jdbc.queryForList("select * from slx_app_user where tenant_id=? and id=?", t, uid);
        if (rows.isEmpty()) {
            throw new ServiceException("用户不存在", 40401);
        }
        Map<String, Object> u = rows.get(0);
        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("userId", String.valueOf(uid));
        profile.put("nickname", strVal(u.get("nickname")));
        profile.put("avatarUrl", null);
        profile.put("phoneMasked", strVal(u.get("phone_mask")));
        profile.put("phone", null);
        profile.put("email", null);
        profile.put("signature", strVal(u.get("signature")));
        profile.put("identity", strVal(u.get("identity")));
        profile.put("status", strVal(u.get("status")));
        profile.put("certStatus", strVal(u.get("cert_status")));
        profile.put("pointsBalance", intVal(u.get("points_balance")));
        profile.put("pointsFrozen", intVal(u.get("points_frozen")));
        profile.put("aiQuotaTotal", intVal(u.get("ai_quota_total")));
        profile.put("aiQuotaUsed", intVal(u.get("ai_quota_used")));
        profile.put("paymentPasswordSet", boolVal(u.get("payment_password_set")));
        profile.put("recommendSwitch", boolVal(u.get("recommend_switch")));
        profile.put("registerChannel", strVal(u.get("register_channel")));
        profile.put("mutedUntil", isoRow(u.get("muted_until")));
        profile.put("bannedUntil", isoRow(u.get("banned_until")));
        profile.put("lastLoginAt", isoRow(u.get("last_login_at")));
        profile.put("deletionStatus", strVal(u.get("deletion_status")));
        profile.put("deletionApplyAt", isoRow(u.get("deletion_apply_at")));
        profile.put("deletionEffectiveAt", isoRow(u.get("deletion_effective_at")));
        profile.put("createdAt", isoRow(u.get("create_time")));
        profile.put("updatedAt", isoRow(u.get("update_time")));

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("profile", profile);
        out.put("identityHistory", new ArrayList<>());
        out.put("studentCertifications", studentCerts(t, uid));
        out.put("teacherCertifications", teacherCerts(t, uid));
        out.put("teacherProfile", teacherProfile(t, uid));
        out.put("appointments", appointments(t, uid));
        out.put("orders", orders(t, uid));
        out.put("pointsLedger", pointsLedger(t, uid));
        out.put("remittances", remittances(t, uid));
        out.put("collectionCount", count("select count(*) from slx_app_interaction where tenant_id=? and user_id=? and action_type in ('collect','favorite')", t, uid));
        out.put("schoolSelectionCount", count("select count(*) from slx_app_school_choice where tenant_id=? and user_id=?", t, uid));
        out.put("followingCount", count("select count(*) from slx_app_follow where tenant_id=? and follower_id=?", t, uid));
        out.put("followerCount", count("select count(*) from slx_app_follow where tenant_id=? and target_id=?", t, uid));
        out.put("recentLogin", null);
        out.put("recentOperationLogs", new ArrayList<>());
        out.put("generatedAt", iso(now()));
        return out;
    }

    private List<Map<String, Object>> studentCerts(String t, long uid) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("select * from slx_student_certification where tenant_id=? and user_id=? order by create_time desc", t, uid)) {
            Map<String, Object> it = new LinkedHashMap<>();
            it.put("certId", String.valueOf(r.get("id")));
            it.put("userId", String.valueOf(uid));
            it.put("realName", strVal(r.get("real_name")));
            it.put("idNoMasked", strVal(r.get("id_no_mask")));
            it.put("status", strVal(r.get("status")));
            it.put("rejectReason", strVal(r.get("reject_reason")));
            it.put("submittedAt", isoRow(r.get("create_time")));
            it.put("reviewedAt", isoRow(r.get("reviewed_at")));
            out.add(it);
        }
        return out;
    }

    private List<Map<String, Object>> teacherCerts(String t, long uid) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("select * from slx_teacher_certification where tenant_id=? and user_id=? order by create_time desc", t, uid)) {
            Map<String, Object> it = new LinkedHashMap<>();
            it.put("certId", String.valueOf(r.get("id")));
            it.put("userId", String.valueOf(uid));
            it.put("realName", strVal(r.get("real_name")));
            it.put("status", strVal(r.get("status")));
            it.put("rejectReason", strVal(r.get("reject_reason")));
            it.put("submittedAt", isoRow(r.get("create_time")));
            it.put("reviewedAt", isoRow(r.get("reviewed_at")));
            out.add(it);
        }
        return out;
    }

    private Map<String, Object> teacherProfile(String t, long uid) {
        List<Map<String, Object>> rows = jdbc.queryForList("select * from slx_teacher_profile where tenant_id=? and user_id=? limit 1", t, uid);
        if (rows.isEmpty()) {
            return null;
        }
        Map<String, Object> r = rows.get(0);
        Map<String, Object> it = new LinkedHashMap<>();
        it.put("teacherId", String.valueOf(r.get("id")));
        it.put("userId", String.valueOf(uid));
        it.put("realName", strVal(r.get("real_name")));
        it.put("city", strVal(r.get("city")));
        it.put("intro", strVal(r.get("intro")));
        it.put("titleCodes", r.get("title_codes"));
        it.put("bookingEnabled", boolVal(r.get("booking_enabled")));
        it.put("responseRate", r.get("response_rate"));
        it.put("certifiedAt", isoRow(r.get("certified_at")));
        return it;
    }

    private List<Map<String, Object>> appointments(String t, long uid) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("select * from slx_appointment where tenant_id=? and student_id=? order by submitted_at desc limit 20", t, uid)) {
            Map<String, Object> it = new LinkedHashMap<>();
            it.put("appointmentId", String.valueOf(r.get("id")));
            it.put("teacherId", String.valueOf(r.get("teacher_id")));
            it.put("teacherName", null);
            it.put("expectedTime", isoRow(r.get("expected_time")));
            it.put("status", strVal(r.get("status")));
            it.put("submittedAt", isoRow(r.get("submitted_at")));
            it.put("source", strVal(r.get("source")));
            out.add(it);
        }
        return out;
    }

    private List<Map<String, Object>> orders(String t, long uid) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("select * from slx_order where tenant_id=? and user_id=? order by create_time desc limit 20", t, uid)) {
            Map<String, Object> it = new LinkedHashMap<>();
            it.put("orderId", String.valueOf(r.get("id")));
            it.put("orderNo", strVal(r.get("order_no")));
            it.put("goodsName", null);
            it.put("payableAmount", r.get("payable_amount"));
            it.put("paidAmount", r.get("paid_amount"));
            it.put("pointsAmount", intVal(r.get("points_amount")));
            it.put("payChannel", strVal(r.get("pay_channel")));
            it.put("status", strVal(r.get("status")));
            it.put("createdAt", isoRow(r.get("create_time")));
            out.add(it);
        }
        return out;
    }

    private List<Map<String, Object>> pointsLedger(String t, long uid) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("select * from slx_points_ledger where tenant_id=? and user_id=? order by create_time desc limit 20", t, uid)) {
            Map<String, Object> it = new LinkedHashMap<>();
            it.put("ledgerId", String.valueOf(r.get("id")));
            it.put("changeType", strVal(r.get("change_type")));
            it.put("changeAmount", intVal(r.get("change_amount")));
            it.put("balanceAfter", intVal(r.get("balance_after")));
            it.put("bizType", strVal(r.get("biz_type")));
            it.put("bizId", strVal(r.get("biz_id")));
            it.put("remark", strVal(r.get("remark")));
            it.put("createdAt", isoRow(r.get("create_time")));
            out.add(it);
        }
        return out;
    }

    private List<Map<String, Object>> remittances(String t, long uid) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("select * from slx_remittance_record where tenant_id=? and user_id=? order by submitted_at desc limit 20", t, uid)) {
            Map<String, Object> it = new LinkedHashMap<>();
            it.put("remittanceId", String.valueOf(r.get("id")));
            it.put("amount", r.get("amount"));
            it.put("currency", strVal(r.get("currency")));
            it.put("status", strVal(r.get("status")));
            it.put("submittedAt", isoRow(r.get("submitted_at")));
            out.add(it);
        }
        return out;
    }

    /** API-USER-STATUS-UPDATE：禁言/封禁/解除并写 user_status_log。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateUserStatus(String userIdRaw, Map<String, Object> body) {
        String t = currentTenant();
        long uid = parseId(userIdRaw, "id");
        List<Map<String, Object>> rows = jdbc.queryForList("select * from slx_app_user where tenant_id=? and id=?", t, uid);
        if (rows.isEmpty()) {
            throw new ServiceException("用户不存在", 40401);
        }
        if (body == null) {
            throw new ServiceException("请求体不能为空", 40001);
        }
        String action = body.get("action") == null ? "" : String.valueOf(body.get("action")).trim().toLowerCase(Locale.ROOT);
        if (!List.of("mute", "ban", "unmute", "unban").contains(action)) {
            throw new ServiceException("action 仅支持 mute/ban/unmute/unban", 40001);
        }
        String reason = body.get("reason") == null ? "" : String.valueOf(body.get("reason")).trim();
        if (reason.isEmpty() || reason.length() > 255) {
            throw new ServiceException("reason 必填且不超过 255 字", 40001);
        }
        LocalDateTime now = now();
        LocalDateTime mutedUntil = null;
        LocalDateTime bannedUntil = null;
        String status;
        if ("mute".equals(action)) {
            Integer days = body.get("durationDays") == null ? null : intVal(body.get("durationDays"));
            if (days == null || !List.of(1, 7, 30).contains(days)) {
                throw new ServiceException("durationDays 仅支持 1/7/30", 40001);
            }
            status = "muted";
            mutedUntil = now.plusDays(days);
        } else if ("ban".equals(action)) {
            status = "banned";
            bannedUntil = parseDateTime(body.get("bannedUntil") == null ? null : String.valueOf(body.get("bannedUntil")), "bannedUntil");
            if (bannedUntil != null && !bannedUntil.isAfter(now)) {
                throw new ServiceException("bannedUntil 必须晚于当前时间", 40001);
            }
        } else if ("unmute".equals(action)) {
            status = "normal";
            mutedUntil = null;
        } else {
            status = "normal";
            bannedUntil = null;
        }
        if ("mute".equals(action)) {
            jdbc.update("update slx_app_user set status=?, muted_until=?, update_time=? where tenant_id=? and id=?", status, mutedUntil, now, t, uid);
        } else if ("ban".equals(action)) {
            jdbc.update("update slx_app_user set status=?, banned_until=?, update_time=? where tenant_id=? and id=?", status, bannedUntil, now, t, uid);
        } else if ("unmute".equals(action)) {
            jdbc.update("update slx_app_user set status=?, muted_until=null, update_time=? where tenant_id=? and id=?", status, now, t, uid);
        } else {
            jdbc.update("update slx_app_user set status=?, banned_until=null, update_time=? where tenant_id=? and id=?", status, now, t, uid);
        }
        long logId = com.baomidou.mybatisplus.core.toolkit.IdWorker.getId();
        jdbc.update("insert into slx_user_status_log (id, tenant_id, user_id, action, reason, start_at, end_at, operator_id, create_time, update_time) "
            + "values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", logId, t, uid, action, reason, now, "unmute".equals(action) || "unban".equals(action) ? now : null, LoginHelper.getUserId(), now, now);
        Map<String, Object> fresh = jdbc.queryForMap("select status, muted_until, banned_until, update_time from slx_app_user where id=?", uid);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("userId", String.valueOf(uid));
        out.put("status", strVal(fresh.get("status")));
        out.put("mutedUntil", isoRow(fresh.get("muted_until")));
        out.put("bannedUntil", isoRow(fresh.get("banned_until")));
        out.put("statusLogId", String.valueOf(logId));
        out.put("updatedAt", isoRow(fresh.get("update_time")));
        return out;
    }

    /** API-USER-LOGS-LIST：用户状态变更 + 后台操作日志合并视图。 */
    public TableDataInfo<Map<String, Object>> userLogs(String userIdRaw, String logType, String action, String operatorId,
                                                        String createdAtFrom, String createdAtTo, Integer page, Integer pageSize) {
        String t = currentTenant();
        long uid = parseId(userIdRaw, "id");
        if (count("select count(*) from slx_app_user where tenant_id=? and id=?", t, uid) == 0) {
            throw new ServiceException("用户不存在", 40401);
        }
        int p = pageNum(page);
        int size = pageSize(pageSize);
        String type = logType == null ? "" : logType.trim();
        LocalDateTime from = parseDateTime(createdAtFrom, "createdAtFrom");
        LocalDateTime to = parseDateTime(createdAtTo, "createdAtTo");
        Long opId = null;
        if (operatorId != null && !operatorId.isBlank()) {
            opId = parseId(operatorId, "operatorId");
        }
        List<Map<String, Object>> all = new ArrayList<>();
        if (type.isEmpty() || "status_change".equals(type)) {
            StringBuilder w = new StringBuilder(" where tenant_id=? and user_id=? ");
            List<Object> a = new ArrayList<>(List.of(t, uid));
            if (action != null && !action.isBlank()) {
                w.append(" and action=? ");
                a.add(action.trim());
            }
            if (opId != null) {
                w.append(" and operator_id=? ");
                a.add(opId);
            }
            if (from != null) {
                w.append(" and create_time>=? ");
                a.add(from);
            }
            if (to != null) {
                w.append(" and create_time<=? ");
                a.add(to);
            }
            for (Map<String, Object> r : jdbc.queryForList("select * from slx_user_status_log " + w + " order by create_time desc", a.toArray())) {
                Map<String, Object> it = new LinkedHashMap<>();
                it.put("logId", String.valueOf(r.get("id")));
                it.put("logType", "status_change");
                it.put("action", strVal(r.get("action")));
                it.put("reason", strVal(r.get("reason")));
                it.put("fromStatus", null);
                it.put("toStatus", null);
                it.put("startAt", isoRow(r.get("start_at")));
                it.put("endAt", isoRow(r.get("end_at")));
                it.put("operatorId", String.valueOf(r.get("operator_id")));
                it.put("operatorName", null);
                it.put("module", null);
                it.put("bizType", "app_user");
                it.put("bizId", String.valueOf(uid));
                it.put("permissionCode", "user:status");
                it.put("requestId", null);
                it.put("ip", null);
                it.put("userAgent", null);
                it.put("beforeJson", null);
                it.put("afterJson", null);
                it.put("diffJson", null);
                it.put("success", true);
                it.put("errorMsg", null);
                it.put("durationMs", null);
                it.put("createdAt", isoRow(r.get("create_time")));
                all.add(it);
            }
        }
        if (type.isEmpty() || "admin_operation".equals(type)) {
            StringBuilder w = new StringBuilder(" where tenant_id=? and biz_type='app_user' and biz_id=? ");
            List<Object> a = new ArrayList<>(List.of(t, String.valueOf(uid)));
            if (action != null && !action.isBlank()) {
                w.append(" and action=? ");
                a.add(action.trim());
            }
            if (opId != null) {
                w.append(" and operator_id=? ");
                a.add(opId);
            }
            if (from != null) {
                w.append(" and oper_time>=? ");
                a.add(from);
            }
            if (to != null) {
                w.append(" and oper_time<=? ");
                a.add(to);
            }
            for (Map<String, Object> r : jdbc.queryForList("select * from sys_oper_log " + w + " order by oper_time desc", a.toArray())) {
                Map<String, Object> it = new LinkedHashMap<>();
                it.put("logId", String.valueOf(r.get("oper_id")));
                it.put("logType", "admin_operation");
                it.put("action", strVal(r.get("action")));
                it.put("reason", null);
                it.put("fromStatus", null);
                it.put("toStatus", null);
                it.put("startAt", null);
                it.put("endAt", null);
                it.put("operatorId", r.get("operator_id") == null ? null : String.valueOf(r.get("operator_id")));
                it.put("operatorName", strVal(r.get("oper_name")));
                it.put("module", strVal(r.get("module")));
                it.put("bizType", strVal(r.get("biz_type")));
                it.put("bizId", strVal(r.get("biz_id")));
                it.put("permissionCode", strVal(r.get("permission_code")));
                it.put("requestId", strVal(r.get("request_id")));
                it.put("ip", strVal(r.get("oper_ip")));
                it.put("userAgent", strVal(r.get("user_agent")));
                it.put("beforeJson", null);
                it.put("afterJson", null);
                it.put("diffJson", null);
                it.put("success", r.get("status") != null && "0".equals(String.valueOf(r.get("status"))));
                it.put("errorMsg", strVal(r.get("error_msg")));
                it.put("durationMs", r.get("duration_ms"));
                it.put("createdAt", isoRow(r.get("oper_time")));
                all.add(it);
            }
        }
        all.sort((x, y) -> String.valueOf(y.get("createdAt")).compareTo(String.valueOf(x.get("createdAt"))));
        int start = Math.min((p - 1) * size, all.size());
        int end = Math.min(start + size, all.size());
        return new TableDataInfo<>(new ArrayList<>(all.subList(start, end)), all.size());
    }

    /** API-USER-CANCELLATION-LIST：注销申请列表（只读）。 */
    public TableDataInfo<Map<String, Object>> cancellations(String keyword, String deletionStatus, String appliedAtFrom, String appliedAtTo,
                                                            String effectiveAtFrom, String effectiveAtTo, Integer page, Integer pageSize) {
        String t = currentTenant();
        StringBuilder where = new StringBuilder(" where tenant_id=? and deletion_status is not null and deletion_status <> 'none' ");
        List<Object> args = new ArrayList<>();
        args.add(t);
        if (keyword != null && !keyword.isBlank()) {
            where.append(" and (nickname like ? or cast(id as char) like ?) ");
            args.add("%" + keyword.trim() + "%");
            args.add("%" + keyword.trim() + "%");
        }
        if (deletionStatus != null && !deletionStatus.isBlank()) {
            where.append(" and deletion_status=? ");
            args.add(deletionStatus.trim());
        }
        LocalDateTime af = parseDateTime(appliedAtFrom, "appliedAtFrom");
        LocalDateTime at = parseDateTime(appliedAtTo, "appliedAtTo");
        LocalDateTime ef = parseDateTime(effectiveAtFrom, "effectiveAtFrom");
        LocalDateTime et = parseDateTime(effectiveAtTo, "effectiveAtTo");
        if (af != null) {
            where.append(" and deletion_apply_at>=? ");
            args.add(af);
        }
        if (at != null) {
            where.append(" and deletion_apply_at<=? ");
            args.add(at);
        }
        if (ef != null) {
            where.append(" and deletion_effective_at>=? ");
            args.add(ef);
        }
        if (et != null) {
            where.append(" and deletion_effective_at<=? ");
            args.add(et);
        }
        int p = pageNum(page);
        int size = pageSize(pageSize);
        Long total = jdbc.queryForObject("select count(*) from slx_app_user " + where, Long.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size);
        qargs.add((p - 1) * size);
        List<Map<String, Object>> rows = jdbc.queryForList("select * from slx_app_user " + where + " order by deletion_apply_at desc, id desc limit ? offset ?", qargs.toArray());
        List<Map<String, Object>> out = new ArrayList<>();
        LocalDateTime now = now();
        for (Map<String, Object> r : rows) {
            Map<String, Object> it = new LinkedHashMap<>();
            it.put("userId", String.valueOf(r.get("id")));
            it.put("nickname", strVal(r.get("nickname")));
            it.put("phoneMasked", strVal(r.get("phone_mask")));
            it.put("deletionStatus", strVal(r.get("deletion_status")));
            LocalDateTime applied = toLdt(r.get("deletion_apply_at"));
            LocalDateTime effective = toLdt(r.get("deletion_effective_at"));
            it.put("appliedAt", iso(applied));
            it.put("effectiveAt", iso(effective));
            long days = 0;
            if (effective != null && effective.isAfter(now)) {
                long secs = java.time.Duration.between(now, effective).getSeconds();
                days = (long) Math.ceil(secs / 86400.0);
            }
            it.put("coolingRemainingDays", days);
            it.put("createdAt", isoRow(r.get("create_time")));
            out.add(it);
        }
        return new TableDataInfo<>(out, total == null ? 0 : total);
    }

    // ================================================================ helpers

    private int count(String sql, Object... args) {
        Integer n = jdbc.queryForObject(sql, Integer.class, args);
        return n == null ? 0 : n;
    }

    private int safeCount(String sql, List<Object> args) {
        try {
            Integer n = jdbc.queryForObject(sql, Integer.class, args.toArray());
            return n == null ? 0 : n;
        } catch (Exception e) {
            return 0;
        }
    }

    private static LocalDateTime toLdt(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof LocalDateTime l) {
            return l;
        }
        if (v instanceof java.sql.Timestamp ts) {
            return ts.toLocalDateTime();
        }
        return null;
    }

    private static String strVal(Object v) {
        return v == null ? null : String.valueOf(v);
    }

    private static Integer intVal(Object v) {
        if (v == null) {
            return 0;
        }
        if (v instanceof Number n) {
            return n.intValue();
        }
        try {
            return Integer.valueOf(String.valueOf(v));
        } catch (Exception e) {
            return 0;
        }
    }

    private static boolean boolVal(Object v) {
        if (v == null) {
            return false;
        }
        if (v instanceof Boolean b) {
            return b;
        }
        return "1".equals(String.valueOf(v)) || "true".equalsIgnoreCase(String.valueOf(v));
    }
}
