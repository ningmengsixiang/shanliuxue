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

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.Year;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 闪留学管理端-教师入驻审核与资料变更审核服务（API-001-FIELDS-002 §7.4–§7.8：
 * API-TEACHER-CERT-LIST / GET / REVIEW、API-TEACHER-CHANGE-LIST / REVIEW）。
 *
 * <p>入驻审核通过后：认证行置 approved、写 certified_at 并开放名师主页（teacher_profile）、
 * 同步 slx_app_user.cert_status；驳回写 reject_code/reject_reason 并置实名/学历为 rejected；
 * 资料变更通过后应用 after_json 到 slx_teacher_profile，驳回保留旧资料。以上均写站内信。</p>
 */
@Service
@RequiredArgsConstructor
public class ShlxTeacherCertService {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> CERT_STATUSES = Set.of("pending", "approved", "rejected", "draft");
    private static final Set<String> SUB_STATUSES = Set.of("pending", "approved", "rejected", "none");
    private static final Set<String> CHANGE_STATUSES = Set.of("pending", "approved", "rejected");
    private static final ZoneOffset CN = ZoneOffset.ofHours(8);

    private final JdbcTemplate jdbc;

    // ================================================================ 教师入驻审核

    /** API-TEACHER-CERT-LIST：教师入驻审核列表。 */
    public TableDataInfo<Map<String, Object>> list(String status, String realnameStatus, String educationStatus,
                                                    String userId, String keyword, String submittedAtFrom,
                                                    String submittedAtTo, Integer page, Integer pageSize) {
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
        appendEnum(where, args, "c.status", status, CERT_STATUSES, "status");
        appendEnum(where, args, "c.realname_status", realnameStatus, SUB_STATUSES, "realnameStatus");
        appendEnum(where, args, "c.education_status", educationStatus, SUB_STATUSES, "educationStatus");
        if (notBlank(userId)) {
            where.append(" and c.user_id = ? ");
            args.add(parseLong(userId.trim(), "userId"));
        }
        if (notBlank(keyword)) {
            where.append(" and (u.nickname like ? or c.real_name like ?) ");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
        }
        if (notBlank(submittedAtFrom)) {
            where.append(" and c.create_time >= ? ");
            args.add(parseDateTime(submittedAtFrom.trim(), "submittedAtFrom"));
        }
        if (notBlank(submittedAtTo)) {
            where.append(" and c.create_time <= ? ");
            args.add(parseDateTime(submittedAtTo.trim(), "submittedAtTo"));
        }
        Integer total = jdbc.queryForObject(
            "select count(*) from slx_teacher_certification c left join slx_app_user u on u.id = c.user_id " + where,
            Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size);
        qargs.add((pageNum - 1) * size);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select c.*, u.nickname as user_nickname from slx_teacher_certification c "
                + "left join slx_app_user u on u.id = c.user_id " + where
                + " order by c.create_time desc, c.id desc limit ? offset ?", qargs.toArray());
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(itemView(row));
        }
        return new TableDataInfo<>(items, total == null ? 0 : total);
    }

    /** API-TEACHER-CERT-GET：教师入驻详情（未带 X-Sensitive-Token 只回掩码，不含完整姓名/证件号与影像 URL）。 */
    public Map<String, Object> detail(long id) {
        Map<String, Object> row = requireCertRow(id);
        Map<String, Object> out = new LinkedHashMap<>(itemView(row));
        Object idFilesRaw = row.get("id_files_json");
        Map<String, Object> idFiles = parseMap(idFilesRaw);
        out.put("profile", profileSnapshot(row.get("user_id")));
        out.put("realName", null);
        out.put("idNo", null);
        out.put("idValidFrom", idFiles.get("validFrom"));
        out.put("idValidUntil", idFiles.get("validUntil"));
        out.put("idFrontFileId", idFiles.get("frontFileId") == null ? null : String.valueOf(idFiles.get("frontFileId")));
        out.put("idBackFileId", idFiles.get("backFileId") == null ? null : String.valueOf(idFiles.get("backFileId")));
        out.put("idFrontUrl", null);
        out.put("idBackUrl", null);
        out.put("liveResultJson", parseMapAny(row.get("live_result_json")));
        out.put("educationCertNo", row.get("education_cert_no"));
        out.put("educationFileId", row.get("education_file_id") == null ? null : String.valueOf(row.get("education_file_id")));
        out.put("educationFileUrl", null);
        out.put("reviewerName", reviewerName(row.get("reviewer_id")));
        return out;
    }

    /** API-TEACHER-CERT-REVIEW：教师入驻通过或驳回（仅 pending 可审）。 */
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
            if (rejectReason.length() > 255) {
                throw new ServiceException("rejectReason 不能超过 255 个字符", 40001);
            }
        }
        Map<String, Object> row = requireCertRow(id);
        String current = str(row.get("status"));
        if (!"pending".equalsIgnoreCase(current)) {
            throw new ServiceException("该教师认证已审核，不能重复审核", 40901);
        }
        long reviewerId = LoginHelper.getUserId();
        Long userId = longVal(row.get("user_id"));
        LocalDateTime now = LocalDateTime.now();
        String newStatus = "APPROVE".equals(action) ? "approved" : "rejected";
        Long teacherProfileId = null;
        String realnameStatus;
        String educationStatus;
        if ("APPROVE".equals(action)) {
            jdbc.update("""
                    update slx_teacher_certification set status = 'approved', realname_status = 'approved',
                        education_status = 'approved', reject_code = null, reject_reason = null, reviewer_id = ?,
                        reviewed_at = now(3), update_time = now(3)
                    where tenant_id = ? and id = ?
                    """, reviewerId, tenant, id);
            realnameStatus = "approved";
            educationStatus = "approved";
            teacherProfileId = ensureCertifiedProfile(tenant, userId, str(row.get("real_name")), now);
        } else {
            jdbc.update("""
                    update slx_teacher_certification set status = 'rejected', reject_code = ?, reject_reason = ?,
                        reviewer_id = ?, reviewed_at = now(3),
                        realname_status = case when realname_status = 'pending' then 'rejected' else realname_status end,
                        education_status = case when education_status = 'pending' then 'rejected' else education_status end,
                        update_time = now(3)
                    where tenant_id = ? and id = ?
                    """, rejectCode, rejectReason, reviewerId, tenant, id);
            List<Map<String, Object>> fresh = jdbc.queryForList(
                "select realname_status, education_status from slx_teacher_certification where tenant_id = ? and id = ?",
                tenant, id);
            realnameStatus = fresh.isEmpty() ? null : str(fresh.get(0).get("realname_status"));
            educationStatus = fresh.isEmpty() ? null : str(fresh.get(0).get("education_status"));
        }
        if (userId != null) {
            jdbc.update("update slx_app_user set cert_status = ?, update_time = now(3) where tenant_id = ? and id = ?",
                newStatus, tenant, userId);
            if ("approved".equals(newStatus)) {
                sendMessage(tenant, userId, "TEACHER_CERT_APPROVED", "教师认证已通过", "教育从业者认证",
                    "你的教育从业者认证已通过，现在可以使用我的学生、offer 墙等全部老师功能。", "TEACHER_CERT", id);
            } else {
                sendMessage(tenant, userId, "TEACHER_CERT_REJECTED", "教师认证已驳回", "教育从业者认证",
                    "驳回原因：" + rejectReason + "。请修改后重新提交。", "TEACHER_CERT", id);
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("certId", String.valueOf(id));
        out.put("status", newStatus);
        out.put("realnameStatus", realnameStatus);
        out.put("educationStatus", educationStatus);
        out.put("rejectCode", rejectCode);
        out.put("rejectReason", rejectReason);
        out.put("reviewedAt", iso(now));
        out.put("reviewerId", String.valueOf(reviewerId));
        out.put("teacherProfileId", teacherProfileId == null ? null : String.valueOf(teacherProfileId));
        out.put("userCertStatus", newStatus);
        return out;
    }

    /** 通过后确保名师主页存在并开放预约（teacher_profile.certified_at + booking_enabled=1）。 */
    private Long ensureCertifiedProfile(String tenant, Long userId, String realName, LocalDateTime now) {
        if (userId == null) {
            return null;
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select id from slx_teacher_profile where tenant_id = ? and user_id = ? order by id desc limit 1", tenant, userId);
        if (rows.isEmpty()) {
            long profileId = IdWorker.getId();
            jdbc.update("""
                    insert into slx_teacher_profile (id, tenant_id, user_id, real_name, expert_countries, tag_codes,
                        title_codes, expert_stages, expert_universities, expert_business, booking_enabled, certified_at,
                        create_time, update_time)
                    values (?, ?, ?, ?, '[]', '[]', '[]', '[]', '[]', '[]', 1, ?, now(3), now(3))
                    """, profileId, tenant, userId, realName, now);
            return profileId;
        }
        long profileId = longVal(rows.get(0).get("id"));
        jdbc.update("update slx_teacher_profile set booking_enabled = 1, certified_at = coalesce(certified_at, ?), "
            + "update_time = now(3) where tenant_id = ? and id = ?", now, tenant, profileId);
        return profileId;
    }

    // ================================================================ 教师资料变更审核

    /** API-TEACHER-CHANGE-LIST：教师资料变更列表。 */
    public TableDataInfo<Map<String, Object>> changeList(String status, String teacherId, String keyword,
                                                          String createdAtFrom, String createdAtTo,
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
        appendEnum(where, args, "c.status", status, CHANGE_STATUSES, "status");
        if (notBlank(teacherId)) {
            where.append(" and c.teacher_id = ? ");
            args.add(parseLong(teacherId.trim(), "teacherId"));
        }
        if (notBlank(keyword)) {
            where.append(" and tp.real_name like ? ");
            args.add("%" + keyword.trim() + "%");
        }
        if (notBlank(createdAtFrom)) {
            where.append(" and c.create_time >= ? ");
            args.add(parseDateTime(createdAtFrom.trim(), "createdAtFrom"));
        }
        if (notBlank(createdAtTo)) {
            where.append(" and c.create_time <= ? ");
            args.add(parseDateTime(createdAtTo.trim(), "createdAtTo"));
        }
        Integer total = jdbc.queryForObject(
            "select count(*) from slx_teacher_profile_change c left join slx_teacher_profile tp on tp.user_id = c.teacher_id "
                + where, Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size);
        qargs.add((pageNum - 1) * size);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select c.*, tp.real_name as teacher_name from slx_teacher_profile_change c "
                + "left join slx_teacher_profile tp on tp.user_id = c.teacher_id " + where
                + " order by c.create_time desc, c.id desc limit ? offset ?", qargs.toArray());
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(changeView(row));
        }
        return new TableDataInfo<>(items, total == null ? 0 : total);
    }

    /** API-TEACHER-CHANGE-REVIEW：教师资料变更通过（应用 after_json）或驳回（保留旧资料）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> reviewChange(long id, Map<String, Object> body) {
        String tenant = currentTenant();
        String action = str(body.get("action"));
        action = action == null ? null : action.trim().toUpperCase(Locale.ROOT);
        if (!"APPROVE".equals(action) && !"REJECT".equals(action)) {
            throw new ServiceException("action 必须为 approve 或 reject", 40001);
        }
        String rejectReason = null;
        if ("REJECT".equals(action)) {
            rejectReason = body.get("rejectReason") == null ? null : String.valueOf(body.get("rejectReason")).trim();
            if (rejectReason == null || rejectReason.isEmpty()) {
                throw new ServiceException("驳回时必须填写驳回原因 rejectReason", 40001);
            }
            if (rejectReason.length() > 255) {
                throw new ServiceException("rejectReason 不能超过 255 个字符", 40001);
            }
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_teacher_profile_change where tenant_id = ? and id = ?", tenant, id);
        if (rows.isEmpty()) {
            throw new ServiceException("资料变更单不存在", 404);
        }
        Map<String, Object> row = rows.get(0);
        if (!"pending".equalsIgnoreCase(str(row.get("status")))) {
            throw new ServiceException("该资料变更单已审核，不能重复审核", 40901);
        }
        long reviewerId = LoginHelper.getUserId();
        Long teacherId = longVal(row.get("teacher_id"));
        LocalDateTime now = LocalDateTime.now();
        String newStatus = "APPROVE".equals(action) ? "approved" : "rejected";
        String appliedAt = null;
        if ("APPROVE".equals(action)) {
            Map<String, Object> after = parseMap(row.get("after_json"));
            applyProfileSnapshot(tenant, teacherId, after, now);
            appliedAt = iso(now);
        }
        jdbc.update("""
                update slx_teacher_profile_change set status = ?, reject_reason = ?, reviewer_id = ?,
                    reviewed_at = now(3), update_time = now(3)
                where tenant_id = ? and id = ?
                """, newStatus, rejectReason, reviewerId, tenant, id);
        if (teacherId != null) {
            if ("approved".equals(newStatus)) {
                sendMessage(tenant, teacherId, "TEACHER_PROFILE_CHANGE_APPROVED", "资料变更已通过", "教育从业者资料",
                    "你的基本资料变更已通过审核并生效。", "TEACHER_PROFILE_CHANGE", id);
            } else {
                sendMessage(tenant, teacherId, "TEACHER_PROFILE_CHANGE_REJECTED", "资料变更已驳回", "教育从业者资料",
                    "驳回原因：" + rejectReason + "。资料维持原样，可修改后重新提交。", "TEACHER_PROFILE_CHANGE", id);
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("changeId", String.valueOf(id));
        out.put("status", newStatus);
        out.put("reviewerId", String.valueOf(reviewerId));
        out.put("reviewedAt", iso(now));
        out.put("rejectReason", rejectReason);
        out.put("appliedAt", appliedAt);
        return out;
    }

    /** 把资料变更单 after_json（TeacherSelfProfile 结构）应用到 slx_teacher_profile（保留 expert_countries/tag_codes）。 */
    private void applyProfileSnapshot(String tenant, Long teacherId, Map<String, Object> after, LocalDateTime now) {
        if (teacherId == null || after == null || after.isEmpty()) {
            return;
        }
        String realName = str(after.get("realName"));
        String education = str(after.get("education"));
        String city = str(after.get("city"));
        String email = str(after.get("email"));
        Integer years = intVal(after.get("yearsOfExperience"));
        Integer workStartYear = years == null ? null : Year.now().getValue() - years;
        String titles = JsonUtils.toJsonString(after.get("titles") == null ? List.of() : after.get("titles"));
        String stages = JsonUtils.toJsonString(after.get("expertiseStages") == null ? List.of() : after.get("expertiseStages"));
        String universities = JsonUtils.toJsonString(
            after.get("expertiseUniversities") == null ? List.of() : after.get("expertiseUniversities"));
        String business = JsonUtils.toJsonString(after.get("expertiseBusiness") == null ? List.of() : after.get("expertiseBusiness"));
        String intro = str(after.get("intro"));
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select id from slx_teacher_profile where tenant_id = ? and user_id = ? order by id desc limit 1", tenant, teacherId);
        if (rows.isEmpty()) {
            jdbc.update("""
                    insert into slx_teacher_profile (id, tenant_id, user_id, real_name, city, email, education_experience,
                        work_start_year, title_codes, expert_stages, expert_countries, expert_universities, expert_business,
                        intro, tag_codes, booking_enabled, create_time, update_time)
                    values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, '[]', ?, ?, ?, '[]', 0, now(3), now(3))
                    """,
                IdWorker.getId(), tenant, teacherId, realName, city, email, education, workStartYear,
                titles, stages, universities, business, intro);
        } else {
            jdbc.update("""
                    update slx_teacher_profile set real_name = ?, city = ?, email = ?, education_experience = ?,
                        work_start_year = ?, title_codes = ?, expert_stages = ?, expert_universities = ?,
                        expert_business = ?, intro = ?, update_time = now(3)
                    where tenant_id = ? and id = ?
                    """,
                realName, city, email, education, workStartYear, titles, stages, universities, business, intro,
                tenant, longVal(rows.get(0).get("id")));
        }
    }

    // ================================================================ 内部

    private void appendEnum(StringBuilder where, List<Object> args, String column, String value, Set<String> allowed,
                            String field) {
        if (!notBlank(value)) {
            return;
        }
        String v = value.trim().toLowerCase(Locale.ROOT);
        if (!allowed.contains(v)) {
            throw new ServiceException(field + " 取值不合法", 40001);
        }
        where.append(" and ").append(column).append(" = ? ");
        args.add(v);
    }

    private Map<String, Object> requireCertRow(long id) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select c.*, u.nickname as user_nickname from slx_teacher_certification c "
                + "left join slx_app_user u on u.id = c.user_id where c.tenant_id = ? and c.id = ? limit 1",
            currentTenant(), id);
        if (rows.isEmpty()) {
            throw new ServiceException("教师认证不存在", 404);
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
        item.put("realnameStatus", lowerOr(row.get("realname_status"), "none"));
        item.put("educationStatus", lowerOr(row.get("education_status"), "none"));
        item.put("school", row.get("school"));
        item.put("degree", row.get("degree"));
        Object issueDate = row.get("issue_date");
        item.put("issueDate", issueDate == null ? null : String.valueOf(issueDate));
        Integer attempt = intVal(row.get("attempt_no"));
        item.put("attemptNo", attempt == null ? 0 : attempt);
        item.put("status", lowerOr(row.get("status"), "draft"));
        item.put("rejectCode", row.get("reject_code"));
        item.put("rejectReason", row.get("reject_reason"));
        item.put("submittedAt", isoRow(row.get("create_time")));
        item.put("reviewedAt", isoRow(row.get("reviewed_at")));
        item.put("reviewerId", row.get("reviewer_id") == null ? null : String.valueOf(row.get("reviewer_id")));
        return item;
    }

    private Map<String, Object> changeView(Map<String, Object> row) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("changeId", String.valueOf(longVal(row.get("id"))));
        item.put("teacherId", row.get("teacher_id") == null ? null : String.valueOf(row.get("teacher_id")));
        item.put("teacherName", row.get("teacher_name"));
        List<String> changed = new ArrayList<>();
        Object rawChanged = row.get("changed_fields");
        if (rawChanged != null) {
            try {
                changed = JsonUtils.parseArray(String.valueOf(rawChanged), String.class);
            } catch (Exception ignored) {
                changed = new ArrayList<>();
            }
        }
        item.put("changedFields", changed);
        item.put("beforeJson", parseMapAny(row.get("before_json")));
        item.put("afterJson", parseMapAny(row.get("after_json")));
        item.put("status", lowerOr(row.get("status"), "pending"));
        item.put("rejectReason", row.get("reject_reason"));
        item.put("reviewerId", row.get("reviewer_id") == null ? null : String.valueOf(row.get("reviewer_id")));
        item.put("reviewedAt", isoRow(row.get("reviewed_at")));
        item.put("createdAt", isoRow(row.get("create_time")));
        return item;
    }

    /** §2.30 TeacherProfileSnapshot（email 属 S2，未带敏感令牌不回显）。 */
    private Map<String, Object> profileSnapshot(Object userIdObj) {
        Long userId = longVal(userIdObj);
        if (userId == null) {
            return null;
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_teacher_profile where tenant_id = ? and user_id = ? order by id desc limit 1",
            currentTenant(), userId);
        if (rows.isEmpty()) {
            return null;
        }
        Map<String, Object> row = rows.get(0);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("teacherProfileId", String.valueOf(longVal(row.get("id"))));
        out.put("userId", String.valueOf(userId));
        out.put("avatarUrl", null);
        out.put("realName", row.get("real_name"));
        out.put("city", row.get("city"));
        out.put("email", null);
        out.put("educationExperience", row.get("education_experience"));
        out.put("workStartYear", intVal(row.get("work_start_year")));
        out.put("titleCodes", toList(row.get("title_codes")));
        out.put("expertStages", toList(row.get("expert_stages")));
        out.put("expertCountries", toList(row.get("expert_countries")));
        out.put("expertUniversities", toList(row.get("expert_universities")));
        out.put("expertBusiness", toList(row.get("expert_business")));
        out.put("intro", row.get("intro"));
        out.put("tagCodes", toList(row.get("tag_codes")));
        Object booking = row.get("booking_enabled");
        out.put("bookingEnabled", booking instanceof Boolean b ? b : (intVal(booking) != null && intVal(booking) == 1));
        Object rate = row.get("response_rate");
        out.put("responseRate", rate instanceof BigDecimal bd ? bd.doubleValue() : (rate instanceof Number n ? n.doubleValue() : null));
        out.put("avgResponseSeconds", intVal(row.get("avg_response_seconds")));
        out.put("certifiedAt", isoRow(row.get("certified_at")));
        out.put("updatedAt", isoRow(row.get("update_time") != null ? row.get("update_time") : row.get("create_time")));
        return out;
    }

    private List<String> toList(Object raw) {
        if (raw == null) {
            return new ArrayList<>();
        }
        try {
            List<String> parsed = JsonUtils.parseArray(String.valueOf(raw), String.class);
            return parsed == null ? new ArrayList<>() : parsed;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private Object parseMapAny(Object raw) {
        if (raw == null) {
            return null;
        }
        try {
            return JsonUtils.parseMap(String.valueOf(raw));
        } catch (Exception e) {
            return null;
        }
    }

    private Map<String, Object> parseMap(Object raw) {
        if (raw == null) {
            return new LinkedHashMap<>();
        }
        try {
            Map<String, Object> parsed = JsonUtils.parseMap(String.valueOf(raw));
            return parsed == null ? new LinkedHashMap<>() : parsed;
        } catch (Exception e) {
            return new LinkedHashMap<>();
        }
    }

    private void sendMessage(String tenant, long userId, String templateCode, String title, String subTitle,
                             String content, String bizType, long bizId) {
        jdbc.update("""
                insert into slx_message_record (id, tenant_id, user_id, template_code, category, title, sub_title,
                    content, biz_type, biz_id, is_read, create_time, update_time)
                values (?, ?, ?, ?, 'SYSTEM', ?, ?, ?, ?, ?, 0, now(3), now(3))
                """,
            IdWorker.getId(), tenant, userId, templateCode, title, subTitle, content, bizType, bizId);
    }

    private String reviewerName(Object reviewerIdObj) {
        Long reviewerId = longVal(reviewerIdObj);
        if (reviewerId == null) {
            return null;
        }
        List<String> names = jdbc.queryForList("select nick_name from sys_user where user_id = ?", String.class, reviewerId);
        return names.isEmpty() ? null : names.get(0);
    }

    private static String currentTenant() {
        String tenant = TenantHelper.getTenantId();
        return tenant == null || tenant.isBlank() ? "000000" : tenant;
    }

    private static boolean notBlank(String v) {
        return v != null && !v.isBlank();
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

    private static String lowerOr(Object value, String fallback) {
        if (value == null) {
            return fallback;
        }
        String s = String.valueOf(value).trim().toLowerCase(Locale.ROOT);
        return s.isEmpty() ? fallback : s;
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