package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.tenant.helper.TenantHelper;
import org.dromara.shlxapp.support.AppView;
import org.dromara.system.domain.SlxAppointment;
import org.dromara.system.service.ShlxAppointmentService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * App 名师预约与老师端「我的学生」服务（API-APP-APPT-001..005、API-APP-TCH-011..015）。
 *
 * <p>闭环：学生提交预约（沿用 ShlxAppointmentService 的 SLA 快照）→ 老师端接受/拒绝 → 完成；
 * 学生可在老师响应前取消。所有状态变化写 slx_appointment_log。</p>
 */
@Service
@RequiredArgsConstructor
public class AppBookingService {

    private static final String TENANT = "000000";

    private final JdbcTemplate jdbc;
    private final ShlxAppointmentService appointmentService;
    private final AppMessageService messageService;

    // ---------------------------------------------------------------- 表单配置

    public Map<String, Object> formConfig() {
        List<Map<String, Object>> fields = new ArrayList<>();
        fields.add(f("teacherId", "选择老师", "teacher", true, null, null, null));
        fields.add(selectField("identity", "身份", true, List.of(opt("STUDENT", "学生本人"), opt("PARENT", "家长"))));
        fields.add(f("currentSchool", "在读学校", "text", false, null, null, 100));
        fields.add(f("grade", "在读年纪", "text", true, null, null, 50));
        fields.add(f("languageScore", "语言成绩", "text", true, null, null, 50));
        fields.add(f("academicScore", "学术成绩", "text", true, null, null, 50));
        fields.add(f("schoolScore", "在校成绩", "text", true, null, null, 20));
        fields.add(multiField("targetCountries", "目标国家", true, 6));
        fields.add(selectField("degree", "申请学位", true, List.of(opt("BACHELOR", "本科"), opt("MASTER", "硕士"), opt("PHD", "博士"))));
        fields.add(multiField("targetUniversityIds", "意向院校", false, 3));
        fields.add(f("major", "申请专业", "text", true, null, null, 100));
        fields.add(f("budget", "留学预算", "text", true, null, null, 50));
        fields.add(f("expectedConsultAt", "期望咨询时间", "datetime", true, null, null, null));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("fields", fields);
        out.put("notice", "预约免费；老师将在 24 小时内响应；老师响应前可取消预约。");
        return out;
    }

    // ---------------------------------------------------------------- 学生侧

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> create(long studentId, Map<String, Object> body) {
        String teacherIdRaw = AppView.str(body.get("teacherId"));
        Long teacherId = AppView.longVal(body.get("teacherId"));
        if (teacherId == null) {
            throw new ServiceException("请选择老师", 400);
        }
        if (teacherId == studentId) {
            throw new ServiceException("不能预约自己", 400);
        }
        if (!teacherExists(teacherId)) {
            throw new ServiceException("老师不存在或未通过认证", 404);
        }
        Map<String, Object> student = jdbc.queryForMap(
            "select * from slx_app_user where tenant_id = ? and id = ?", TENANT, studentId);
        String identity = AppView.upper(student.get("identity"));
        if (identity == null || "EDUCATOR".equals(identity)) {
            throw new ServiceException("请先选择学生身份", 40311);
        }
        if (!"APPROVED".equals(AppView.upper(student.get("cert_status")))) {
            throw new ServiceException("预约名师咨询需先完成实名认证", 40312);
        }
        String appointmentIdentity = AppView.upper(body.get("identity"));
        if (!"STUDENT".equals(appointmentIdentity) && !"PARENT".equals(appointmentIdentity)) {
            throw new ServiceException("请选择预约身份（学生本人/家长）", 400);
        }
        String grade = requireText(body.get("grade"), "在读年纪");
        String languageScore = requireText(body.get("languageScore"), "语言成绩");
        String academicScore = requireText(body.get("academicScore"), "学术成绩");
        String schoolScoreText = requireText(body.get("schoolScore"), "在校成绩");
        BigDecimal schoolScore;
        try {
            schoolScore = new BigDecimal(schoolScoreText.trim());
        } catch (NumberFormatException e) {
            throw new ServiceException("在校成绩格式不正确", 400);
        }
        List<String> targetCountries = AppView.stringList(body.get("targetCountries"));
        if (targetCountries.isEmpty()) {
            throw new ServiceException("请选择目标国家", 400);
        }
        if (targetCountries.size() > 6) {
            throw new ServiceException("目标国家最多选择 6 个", 400);
        }
        String degree = requireText(body.get("degree"), "申请学位");
        List<String> targetUniversities = AppView.stringList(body.get("targetUniversityIds"));
        if (targetUniversities.size() > 3) {
            throw new ServiceException("意向院校最多选择 3 个", 400);
        }
        String major = requireText(body.get("major"), "申请专业");
        String budget = requireText(body.get("budget"), "留学预算");
        LocalDateTime expectedAt = parseDateTime(body.get("expectedConsultAt"));
        if (expectedAt == null) {
            throw new ServiceException("请选择期望咨询时间", 400);
        }
        if (expectedAt.isBefore(LocalDateTime.now().minusMinutes(1))) {
            throw new ServiceException("期望咨询时间不能早于当前时间", 400);
        }
        String currentSchool = body.get("currentSchool") == null ? null : String.valueOf(body.get("currentSchool")).trim();

        Long appointmentId;
        TenantHelper.setDynamic(TENANT);
        try {
            SlxAppointment created = appointmentService.submit(studentId, teacherId, "app", LocalDateTime.now());
            appointmentId = created.getId();
            jdbc.update("""
                    update slx_appointment set identity_type = ?, school_name = ?, grade = ?, language_score_text = ?,
                        academic_score_text = ?, school_score = ?, target_countries = ?, degree = ?, target_universities = ?,
                        major = ?, budget = ?, expected_time = ?, update_time = now(3)
                    where id = ?
                    """,
                appointmentIdentity.toLowerCase(), currentSchool, grade.trim(), languageScore.trim(), academicScore.trim(),
                schoolScore, AppView.mapper().valueToTree(targetCountries).toString(), degree.trim(),
                AppView.mapper().valueToTree(targetUniversities).toString(), major.trim(), budget.trim(), expectedAt,
                appointmentId);
            log(appointmentId, "submit", "student", studentId, "App 提交预约");
            messageService.send(teacherId, "APPT_SUBMITTED", "APPOINTMENT", "新的预约申请",
                "学生「" + AppView.str(student.get("nickname")) + "」提交了名师预约",
                "请在 24 小时内进入「我的学生」处理该预约。", "APPOINTMENT", appointmentId);
        } finally {
            TenantHelper.clearDynamic();
        }
        return appointmentView(appointmentId, studentId, null);
    }

    public Map<String, Object> listMine(long studentId, String status, String cursor, Integer limit) {
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        StringBuilder where = new StringBuilder(" a.tenant_id = ? and a.student_id = ? ");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        args.add(studentId);
        if (status != null && !status.isBlank()) {
            where.append(" and a.status = ? ");
            args.add(status.trim().toLowerCase());
        }
        Integer total = jdbc.queryForObject("select count(*) from slx_appointment a where " + where, Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size + 1);
        qargs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select a.*, tp.real_name as teacher_name, su.nickname as student_name from slx_appointment a "
                + "left join slx_teacher_profile tp on tp.user_id = a.teacher_id "
                + "left join slx_app_user su on su.id = a.student_id where " + where
                + " order by a.submitted_at desc, a.id desc limit ? offset ?", qargs.toArray());
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(appointmentView(row));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("hasMore", hasMore);
        out.put("nextCursor", hasMore ? String.valueOf(offset + size) : null);
        out.put("total", total);
        return out;
    }

    public Map<String, Object> detail(long studentId, long appointmentId) {
        Map<String, Object> row = requireOwnedByStudent(studentId, appointmentId);
        return appointmentView(row);
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> cancel(long studentId, long appointmentId) {
        Map<String, Object> row = requireOwnedByStudent(studentId, appointmentId);
        String status = AppView.str(row.get("status"));
        if (!"pending".equalsIgnoreCase(status)) {
            throw new ServiceException("老师已响应，无法取消预约；如需调整请与老师协商后重新提交", 40901);
        }
        jdbc.update("update slx_appointment set status = 'cancelled', update_time = now(3) where id = ? and student_id = ?",
            appointmentId, studentId);
        log(appointmentId, "cancel", "student", studentId, "学生取消预约（老师响应前）");
        Long teacher = AppView.longVal(row.get("teacher_id"));
        if (teacher != null) {
            messageService.send(teacher, "APPT_CANCELLED", "APPOINTMENT", "学生取消了预约",
                "预约 " + appointmentId + " 已被学生取消", "该预约在老师响应前被学生取消，无需处理。", "APPOINTMENT", appointmentId);
        }
        return appointmentView(appointmentId, studentId, null);
    }

    // ---------------------------------------------------------------- 老师侧

    public Map<String, Object> teacherStudents(long teacherId, String status, String cursor, Integer limit) {
        requireEducator(teacherId);
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        StringBuilder where = new StringBuilder(" a.tenant_id = ? and a.teacher_id = ? ");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        args.add(teacherId);
        if (status != null && !status.isBlank()) {
            where.append(" and a.status = ? ");
            args.add(status.trim().toLowerCase());
        }
        Integer total = jdbc.queryForObject("select count(*) from slx_appointment a where " + where, Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size + 1);
        qargs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select a.*, su.nickname as student_name from slx_appointment a "
                + "left join slx_app_user su on su.id = a.student_id where " + where
                + " order by a.submitted_at desc, a.id desc limit ? offset ?", qargs.toArray());
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("appointmentId", String.valueOf(AppView.longVal(row.get("id"))));
            item.put("studentName", AppView.str(row.get("student_name")));
            item.put("studentAvatarUrl", null);
            item.put("status", AppView.upper(row.get("status")));
            item.put("submittedAt", AppView.iso(row.get("submitted_at")));
            item.put("expectedConsultAt", AppView.iso(row.get("expected_time")));
            item.put("source", AppView.str(row.get("source")));
            items.add(item);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("hasMore", hasMore);
        out.put("nextCursor", hasMore ? String.valueOf(offset + size) : null);
        out.put("total", total);
        return out;
    }

    public Map<String, Object> teacherStudentDetail(long teacherId, long appointmentId) {
        requireEducator(teacherId);
        Map<String, Object> row = requireOwnedByTeacher(teacherId, appointmentId);
        Map<String, Object> out = new LinkedHashMap<>(appointmentView(row));
        String status = AppView.str(row.get("status"));
        boolean contactAvailable = "accepted".equalsIgnoreCase(status) || "completed".equalsIgnoreCase(status);
        out.put("contactAvailable", contactAvailable);
        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("nickname", AppView.str(row.get("student_name")));
        Object studentId = row.get("student_id");
        if (studentId != null) {
            List<Map<String, Object>> users = jdbc.queryForList(
                "select identity, cert_status, phone_mask from slx_app_user where tenant_id = ? and id = ?", TENANT, studentId);
            if (!users.isEmpty()) {
                Map<String, Object> u = users.get(0);
                profile.put("identity", AppView.upper(u.get("identity")));
                profile.put("certStatus", AppView.upper(u.get("cert_status")));
                if (contactAvailable) {
                    profile.put("phoneMasked", u.get("phone_mask"));
                }
            }
        }
        out.put("studentProfile", profile);
        return out;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> accept(long teacherId, long appointmentId) {
        requireEducator(teacherId);
        Map<String, Object> row = requireOwnedByTeacher(teacherId, appointmentId);
        if (!"pending".equalsIgnoreCase(AppView.str(row.get("status")))) {
            throw new ServiceException("当前预约状态不可接受", 40902);
        }
        jdbc.update("update slx_appointment set status = 'accepted', accepted_at = now(3), "
            + "first_response_at = coalesce(first_response_at, now(3)), update_time = now(3) where id = ? and teacher_id = ?",
            appointmentId, teacherId);
        log(appointmentId, "accept", "teacher", teacherId, "老师接受预约");
        notifyStudent(row, "APPT_ACCEPTED", "老师已接受预约", "老师已接受您的预约，请按约定时间进行咨询。", appointmentId);
        return appointmentView(appointmentId, null, teacherId);
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> reject(long teacherId, long appointmentId, String reason) {
        requireEducator(teacherId);
        if (reason == null || reason.isBlank()) {
            throw new ServiceException("请填写拒绝原因", 400);
        }
        Map<String, Object> row = requireOwnedByTeacher(teacherId, appointmentId);
        if (!"pending".equalsIgnoreCase(AppView.str(row.get("status")))) {
            throw new ServiceException("当前预约状态不可拒绝", 40902);
        }
        jdbc.update("update slx_appointment set status = 'rejected', reason = ?, first_response_at = coalesce(first_response_at, now(3)), "
            + "update_time = now(3) where id = ? and teacher_id = ?", reason.trim(), appointmentId, teacherId);
        log(appointmentId, "reject", "teacher", teacherId, reason.trim());
        notifyStudent(row, "APPT_REJECTED", "老师未接受预约", "拒绝原因：" + reason.trim(), appointmentId);
        return appointmentView(appointmentId, null, teacherId);
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> complete(long teacherId, long appointmentId) {
        requireEducator(teacherId);
        Map<String, Object> row = requireOwnedByTeacher(teacherId, appointmentId);
        if (!"accepted".equalsIgnoreCase(AppView.str(row.get("status")))) {
            throw new ServiceException("仅已接受的预约可标记完成", 40903);
        }
        jdbc.update("update slx_appointment set status = 'completed', completed_at = now(3), update_time = now(3) "
            + "where id = ? and teacher_id = ?", appointmentId, teacherId);
        log(appointmentId, "complete", "teacher", teacherId, "老师标记预约完成");
        notifyStudent(row, "APPT_COMPLETED", "咨询已完成", "本次名师咨询已结束。", appointmentId);
        return appointmentView(appointmentId, null, teacherId);
    }

    // ---------------------------------------------------------------- 内部

    private boolean teacherExists(long teacherId) {
        Integer n = jdbc.queryForObject(
            "select count(*) from slx_teacher_profile p join slx_app_user u on u.id = p.user_id "
                + "where p.tenant_id = ? and p.user_id = ? and u.identity = 'educator' and u.status = 'normal' "
                + "and exists (select 1 from slx_teacher_certification c where c.user_id = p.user_id and c.status = 'approved')",
            Integer.class, TENANT, teacherId);
        return n != null && n > 0;
    }

    private void requireEducator(long userId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select identity, status from slx_app_user where tenant_id = ? and id = ?", TENANT, userId);
        if (rows.isEmpty() || !"educator".equalsIgnoreCase(AppView.str(rows.get(0).get("identity")))) {
            throw new ServiceException("仅认证老师可访问「我的学生」", 40313);
        }
    }

    private Map<String, Object> requireOwnedByStudent(long studentId, long appointmentId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select a.*, tp.real_name as teacher_name, su.nickname as student_name from slx_appointment a "
                + "left join slx_teacher_profile tp on tp.user_id = a.teacher_id "
                + "left join slx_app_user su on su.id = a.student_id "
                + "where a.tenant_id = ? and a.id = ? and a.student_id = ?", TENANT, appointmentId, studentId);
        if (rows.isEmpty()) {
            throw new ServiceException("预约不存在", 404);
        }
        return rows.get(0);
    }

    private Map<String, Object> requireOwnedByTeacher(long teacherId, long appointmentId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select a.*, tp.real_name as teacher_name, su.nickname as student_name from slx_appointment a "
                + "left join slx_teacher_profile tp on tp.user_id = a.teacher_id "
                + "left join slx_app_user su on su.id = a.student_id "
                + "where a.tenant_id = ? and a.id = ? and a.teacher_id = ?", TENANT, appointmentId, teacherId);
        if (rows.isEmpty()) {
            throw new ServiceException("预约不存在", 404);
        }
        return rows.get(0);
    }

    private Map<String, Object> appointmentView(long appointmentId, Long studentId, Long teacherId) {
        List<Map<String, Object>> rows;
        if (teacherId != null) {
            rows = jdbc.queryForList(
                "select a.*, tp.real_name as teacher_name, su.nickname as student_name from slx_appointment a "
                    + "left join slx_teacher_profile tp on tp.user_id = a.teacher_id "
                    + "left join slx_app_user su on su.id = a.student_id where a.tenant_id = ? and a.id = ?",
                TENANT, appointmentId);
        } else {
            rows = jdbc.queryForList(
                "select a.*, tp.real_name as teacher_name, su.nickname as student_name from slx_appointment a "
                    + "left join slx_teacher_profile tp on tp.user_id = a.teacher_id "
                    + "left join slx_app_user su on su.id = a.student_id where a.tenant_id = ? and a.id = ?",
                TENANT, appointmentId);
        }
        if (rows.isEmpty()) {
            throw new ServiceException("预约不存在", 404);
        }
        return appointmentView(rows.get(0));
    }

    private Map<String, Object> appointmentView(Map<String, Object> row) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("appointmentId", String.valueOf(AppView.longVal(row.get("id"))));
        out.put("teacherId", row.get("teacher_id") == null ? null : String.valueOf(row.get("teacher_id")));
        out.put("teacherName", AppView.str(row.get("teacher_name")));
        out.put("teacherAvatarUrl", null);
        out.put("studentId", row.get("student_id") == null ? null : String.valueOf(row.get("student_id")));
        out.put("studentName", AppView.str(row.get("student_name")));
        out.put("status", AppView.upper(row.get("status")));
        out.put("submittedAt", AppView.iso(row.get("submitted_at")));
        out.put("respondedAt", AppView.iso(row.get("first_response_at")));
        out.put("rejectReason", AppView.str(row.get("reason")));
        out.put("expectedConsultAt", AppView.iso(row.get("expected_time")));
        Map<String, Object> form = new LinkedHashMap<>();
        form.put("identity", AppView.upper(row.get("identity_type")));
        form.put("currentSchool", AppView.str(row.get("school_name")));
        form.put("grade", AppView.str(row.get("grade")));
        form.put("languageScore", AppView.str(row.get("language_score_text")));
        form.put("academicScore", AppView.str(row.get("academic_score_text")));
        form.put("schoolScore", row.get("school_score") == null ? null : String.valueOf(row.get("school_score")));
        form.put("targetCountries", AppView.stringList(row.get("target_countries")));
        form.put("degree", AppView.str(row.get("degree")));
        form.put("targetUniversityIds", AppView.stringList(row.get("target_universities")));
        form.put("major", AppView.str(row.get("major")));
        form.put("budget", AppView.str(row.get("budget")));
        out.put("form", form);
        out.put("teacherReply", null);
        return out;
    }

    /** 预约状态变化后给预约学生写一条站内信（APPOINTMENT 类）。 */
    private void notifyStudent(Map<String, Object> appointmentRow, String templateCode, String title, String content, long appointmentId) {
        Long student = AppView.longVal(appointmentRow.get("student_id"));
        if (student != null) {
            messageService.send(student, templateCode, "APPOINTMENT", title,
                "预约 " + appointmentId, content, "APPOINTMENT", appointmentId);
        }
    }

    private void log(long appointmentId, String action, String operatorType, long operatorId, String remark) {
        jdbc.update("""
                insert into slx_appointment_log (id, tenant_id, appointment_id, action, operator_type, operator_id, remark, create_time)
                values (?, ?, ?, ?, ?, ?, ?, now(3))
                """,
            IdWorker.getId(), TENANT, appointmentId, action, operatorType, operatorId, remark);
    }

    private static String requireText(Object value, String label) {
        if (value == null || String.valueOf(value).isBlank()) {
            throw new ServiceException("请填写" + label, 400);
        }
        return String.valueOf(value);
    }

    private static LocalDateTime parseDateTime(Object value) {
        if (value == null || String.valueOf(value).isBlank()) {
            return null;
        }
        String text = String.valueOf(value).trim();
        try {
            return OffsetDateTime.parse(text).toLocalDateTime();
        } catch (Exception ignored) {
            // try local date time
        }
        try {
            return LocalDateTime.parse(text);
        } catch (Exception e) {
            return null;
        }
    }

    private static Map<String, Object> f(String key, String label, String type, boolean required,
                                         List<Map<String, Object>> options, Integer maxSelections, Integer maxLength) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("key", key);
        m.put("label", label);
        m.put("type", type);
        m.put("required", required);
        if (options != null) {
            m.put("options", options);
        }
        if (maxSelections != null) {
            m.put("maxSelections", maxSelections);
        }
        if (maxLength != null) {
            m.put("maxLength", maxLength);
        }
        return m;
    }

    private static Map<String, Object> selectField(String key, String label, boolean required, List<Map<String, Object>> options) {
        return f(key, label, "single_select", required, options, null, null);
    }

    private static Map<String, Object> multiField(String key, String label, boolean required, int maxSelections) {
        return f(key, label, "multi_select", required, null, maxSelections, null);
    }

    private static Map<String, Object> opt(String key, String label) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("key", key);
        m.put("label", label);
        return m;
    }

    private static int normalizeLimit(Integer limit) {
        if (limit == null) {
            return 20;
        }
        return Math.max(1, Math.min(limit, 50));
    }

    private static int parseCursor(String cursor) {
        if (cursor == null || cursor.isBlank()) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(cursor.trim()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}