package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.shlxapp.support.AppView;
import org.dromara.system.service.ShlxPhoneCrypto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * App 老师端服务（API-002 TCH 域 API-APP-TCH-001..010）：
 * 概览、基本资料（多选上限 8，认证通过后编辑走资料变更审核单）、认证中心、
 * 实名/学历认证提交、资料提交审核、offer 墙维护。
 *
 * <p>数据真源：slx_teacher_profile / slx_teacher_certification /
 * slx_teacher_profile_change / slx_offer_wall_item。</p>
 */
@Service
@RequiredArgsConstructor
public class AppTeacherService {

    private static final String TENANT = "000000";
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern ID_NUMBER = Pattern.compile("^\\d{17}[\\dXx]$");
    private static final List<String> PROFILE_FIELDS = List.of(
        "realName", "education", "city", "email", "yearsOfExperience",
        "titles", "expertiseStages", "expertiseUniversities", "expertiseBusiness", "intro");

    private final JdbcTemplate jdbc;
    private final AppMessageService messageService;
    private final ShlxPhoneCrypto phoneCrypto;
    private final AppFileUrlResolver fileUrlResolver;

    // ---------------------------------------------------------------- 概览

    /** API-APP-TCH-001：老师端概览（认证状态 / 资料是否完善 / 待处理学生数 / offer 数 / 是否可用老师功能）。 */
    public Map<String, Object> overview(long userId) {
        requireEducator(userId);
        Map<String, Object> cert = latestCert(userId);
        String certStatus = cert == null ? "NONE" : normalizeStatus(cert.get("status"), "NONE");
        Map<String, Object> profile = profileRow(userId);
        Integer pending = jdbc.queryForObject(
            "select count(*) from slx_appointment where tenant_id = ? and teacher_id = ? and status = 'pending'",
            Integer.class, TENANT, userId);
        Integer offers = jdbc.queryForObject(
            "select count(*) from slx_offer_wall_item where tenant_id = ? and teacher_id = ? and status = 'approved'",
            Integer.class, TENANT, userId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("teacherCertStatus", certStatus);
        out.put("profileCompleted", profileCompleted(profile));
        out.put("pendingStudentCount", pending == null ? 0 : pending);
        out.put("offerCount", offers == null ? 0 : offers);
        out.put("canUseTeacherFeatures", "APPROVED".equals(certStatus));
        out.put("rejectReason", "REJECTED".equals(certStatus) && cert != null ? cert.get("reject_reason") : null);
        return out;
    }

    private boolean profileCompleted(Map<String, Object> profile) {
        if (profile == null) {
            return false;
        }
        return notBlank(profile.get("real_name")) && notBlank(profile.get("education_experience"))
            && notBlank(profile.get("city")) && profile.get("work_start_year") != null
            && notBlank(profile.get("intro")) && !AppView.stringList(profile.get("expert_stages")).isEmpty();
    }

    // ---------------------------------------------------------------- 基本资料

    /** API-APP-TCH-002：老师基本资料（本人）。待审变更期间返回「已保存待审」内容；对外主页仍展示旧资料。 */
    public Map<String, Object> getProfile(long userId) {
        requireEducator(userId);
        Map<String, Object> cert = latestCert(userId);
        if (cert != null && "APPROVED".equals(normalizeStatus(cert.get("status"), "NONE"))) {
            Map<String, Object> pending = pendingChange(userId);
            if (pending != null) {
                return snapshotView(AppView.map(pending.get("after_json")));
            }
        }
        Map<String, Object> row = profileRow(userId);
        return row == null ? emptyProfileView() : profileView(row);
    }

    /**
     * API-APP-TCH-003：保存老师基本资料（多选上限 8）。
     *
     * <p>未通过认证：直接保存到 slx_teacher_profile（草稿）；整体审核中不可修改（400）；
     * 已通过认证：不覆盖对外资料，生成/更新一张待审核的「资料变更单」，对外继续展示旧资料直至审核通过。</p>
     */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> saveProfile(long userId, Map<String, Object> body) {
        requireEducator(userId);
        Map<String, Object> cert = latestCert(userId);
        String certStatus = cert == null ? "NONE" : normalizeStatus(cert.get("status"), "NONE");
        if ("PENDING".equals(certStatus)) {
            throw new ServiceException("老师认证审核中，暂不可修改基本资料", 400);
        }

        String realName = requireText(body.get("realName"), "姓名", 50);
        String education = optionalText(body.get("education"), "教育经历", 500);
        String city = optionalText(body.get("city"), "城市", 50);
        String email = optionalText(body.get("email"), "邮箱", 100);
        if (email != null && !EMAIL.matcher(email).matches()) {
            throw new ServiceException("邮箱格式不正确", 400);
        }
        Integer years = optionalInt(body.get("yearsOfExperience"), "从业年限");
        if (years != null && (years < 0 || years > 60)) {
            throw new ServiceException("从业年限应在 0-60 之间", 400);
        }
        List<String> titles = optionalList(body.get("titles"), "教师职称", 20, 30);
        List<String> stages = optionalList(body.get("expertiseStages"), "擅长阶段", 8, 30);
        List<String> universities = optionalList(body.get("expertiseUniversities"), "擅长院校", 8, 60);
        List<String> business = optionalList(body.get("expertiseBusiness"), "擅长业务", 8, 30);
        String intro = optionalText(body.get("intro"), "个人介绍", 2000);
        Integer workStartYear = years == null ? null : Year.now().getValue() - years;

        Map<String, Object> afterView = new LinkedHashMap<>();
        afterView.put("realName", realName);
        afterView.put("education", education);
        afterView.put("city", city);
        afterView.put("email", email);
        afterView.put("yearsOfExperience", years);
        afterView.put("titles", titles);
        afterView.put("expertiseStages", stages);
        afterView.put("expertiseUniversities", universities);
        afterView.put("expertiseBusiness", business);
        afterView.put("intro", intro);

        if ("APPROVED".equals(certStatus)) {
            Map<String, Object> applied = profileRow(userId);
            Map<String, Object> beforeView = applied == null ? emptyProfileView() : profileView(applied);
            List<String> changed = new ArrayList<>();
            for (String f : PROFILE_FIELDS) {
                if (!Objects.equals(beforeView.get(f), afterView.get(f))) {
                    changed.add(f);
                }
            }
            if (!changed.isEmpty()) {
                upsertPendingChange(userId, changed, beforeView, afterView);
            }
            return afterView;
        }

        // 未认证 / 已驳回 / 草稿：直接写入本表（保留 expert_countries / tag_codes 等未在本接口的字段）
        String titlesJson = toJson(titles);
        String stagesJson = toJson(stages);
        String universitiesJson = toJson(universities);
        String businessJson = toJson(business);
        Map<String, Object> existing = profileRow(userId);
        if (existing == null) {
            jdbc.update("""
                    insert into slx_teacher_profile (id, tenant_id, user_id, real_name, city, email, education_experience,
                        work_start_year, title_codes, expert_stages, expert_countries, expert_universities, expert_business,
                        intro, tag_codes, booking_enabled, create_time, update_time)
                    values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, '[]', ?, ?, ?, '[]', 0, now(3), now(3))
                    """,
                IdWorker.getId(), TENANT, userId, realName, city, email, education, workStartYear,
                titlesJson, stagesJson, universitiesJson, businessJson, intro);
        } else {
            jdbc.update("""
                    update slx_teacher_profile set real_name = ?, city = ?, email = ?, education_experience = ?,
                        work_start_year = ?, title_codes = ?, expert_stages = ?, expert_universities = ?,
                        expert_business = ?, intro = ?, update_time = now(3)
                    where tenant_id = ? and user_id = ?
                    """,
                realName, city, email, education, workStartYear, titlesJson, stagesJson, universitiesJson,
                businessJson, intro, TENANT, userId);
        }
        return afterView;
    }

    /**
     * API-APP-TCH-004：提交老师资料审核。
     *
     * <p>未认证：校验基本资料完整且实名/学历已提交，整体状态置 pending、attempt_no 递增；
     * 已认证：确认待审核的资料变更单已提交；审核中不可重复提交。</p>
     */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> submitProfile(long userId) {
        requireEducator(userId);
        Map<String, Object> cert = latestCert(userId);
        String certStatus = cert == null ? "NONE" : normalizeStatus(cert.get("status"), "NONE");
        if ("APPROVED".equals(certStatus)) {
            Map<String, Object> pending = pendingChange(userId);
            if (pending == null) {
                throw new ServiceException("资料未变更，无需提交审核", 400);
            }
            return ack("资料变更已提交审核");
        }
        if ("PENDING".equals(certStatus)) {
            throw new ServiceException("老师认证审核中，请耐心等待", 400);
        }
        Map<String, Object> profile = profileRow(userId);
        if (!profileCompleted(profile)) {
            throw new ServiceException("请先完善基本资料（姓名、教育经历、城市、从业时间、擅长阶段、个人介绍）", 400);
        }
        if (cert == null) {
            throw new ServiceException("请先完成实名认证与学历认证", 400);
        }
        String rs = normalizeStatus(cert.get("realname_status"), "NONE");
        String es = normalizeStatus(cert.get("education_status"), "NONE");
        if (!("PENDING".equals(rs) || "APPROVED".equals(rs)) || !("PENDING".equals(es) || "APPROVED".equals(es))) {
            throw new ServiceException("请先完成实名认证与学历认证后再提交审核", 400);
        }
        Integer attempt = AppView.intVal(cert.get("attempt_no"));
        int nextAttempt = (attempt == null ? 0 : attempt) + 1;
        Long certId = AppView.longVal(cert.get("id"));
        jdbc.update("""
                update slx_teacher_certification set status = 'pending', attempt_no = ?, reject_code = null,
                    reject_reason = null, reviewer_id = null, reviewed_at = null, update_time = now(3)
                where tenant_id = ? and id = ?
                """, nextAttempt, TENANT, certId);
        messageService.send(userId, "TEACHER_CERT_SUBMITTED", "SYSTEM", "教师认证资料已提交",
            "平台将在 1 个工作日内完成审核", "你的教育从业者认证资料已提交，审核结果将通过消息通知你。", "TEACHER_CERT", certId);
        return ack("已提交审核");
    }

    // ---------------------------------------------------------------- 认证中心

    /** API-APP-TCH-005：老师认证中心（实名 / 学历状态与驳回原因）。 */
    public Map<String, Object> certifications(long userId) {
        requireEducator(userId);
        Map<String, Object> cert = latestCert(userId);
        String rs = cert == null ? "NONE" : normalizeStatus(cert.get("realname_status"), "NONE");
        String es = cert == null ? "NONE" : normalizeStatus(cert.get("education_status"), "NONE");
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("realNameStatus", rs);
        out.put("educationStatus", es);
        out.put("realNameRejectReason", "REJECTED".equals(rs) && cert != null ? cert.get("reject_reason") : null);
        out.put("educationRejectReason", "REJECTED".equals(es) && cert != null ? cert.get("reject_reason") : null);
        return out;
    }

    /** API-APP-TCH-006：提交老师实名认证（身份证 OCR 确认 + 活体结果；已认证或审核中不可重复提交）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> submitRealName(long userId, Map<String, Object> body) {
        requireEducator(userId);
        String name = requireText(body.get("name"), "真实姓名", 50);
        String idNumber = body.get("idNumber") == null ? "" : String.valueOf(body.get("idNumber")).trim();
        if (!ID_NUMBER.matcher(idNumber).matches()) {
            throw new ServiceException("证件号格式不正确", 400);
        }
        Long frontFileId = AppView.longVal(body.get("frontFileId"));
        Long backFileId = AppView.longVal(body.get("backFileId"));
        if (frontFileId == null || backFileId == null) {
            throw new ServiceException("请上传身份证头像面与国徽面", 400);
        }
        if (!isTrue(body.get("ocrConfirmed"))) {
            throw new ServiceException("请先确认 OCR 识别信息", 400);
        }
        LocalDate validFrom = parseDate(body.get("validFrom"), "validFrom");
        LocalDate validUntil = parseDate(body.get("validUntil"), "validUntil");
        if (validFrom != null && validUntil != null && validUntil.isBefore(validFrom)) {
            throw new ServiceException("证件有效期止不能早于有效期起", 400);
        }
        String livenessResult = optionalText(body.get("livenessResult"), "活体检测结果", 64);

        Map<String, Object> cert = latestCert(userId);
        String certStatus = cert == null ? "NONE" : normalizeStatus(cert.get("status"), "NONE");
        if ("APPROVED".equals(certStatus)) {
            throw new ServiceException("已完成教师认证，无需重复提交实名认证", 400);
        }
        if ("PENDING".equals(certStatus)) {
            throw new ServiceException("老师认证审核中，请耐心等待", 400);
        }

        Map<String, Object> idFiles = new LinkedHashMap<>();
        idFiles.put("frontFileId", String.valueOf(frontFileId));
        idFiles.put("backFileId", String.valueOf(backFileId));
        idFiles.put("validFrom", validFrom == null ? null : validFrom.toString());
        idFiles.put("validUntil", validUntil == null ? null : validUntil.toString());
        Map<String, Object> live = new LinkedHashMap<>();
        live.put("livenessResult", livenessResult);
        live.put("verified", livenessResult != null);
        live.put("source", livenessResult == null ? "not_provided" : "client_reported");

        if (cert == null) {
            jdbc.update("""
                    insert into slx_teacher_certification (id, tenant_id, user_id, status, real_name, id_no_cipher,
                        id_no_mask, id_no_hash, id_files_json, live_result_json, realname_status, education_status,
                        create_time, update_time)
                    values (?, ?, ?, 'draft', ?, ?, ?, ?, ?, ?, 'pending', 'none', now(3), now(3))
                    """,
                IdWorker.getId(), TENANT, userId, name, phoneCrypto.encrypt(idNumber), AppMeService.maskIdNumber(idNumber),
                phoneCrypto.hmac(idNumber), toJson(idFiles), toJson(live));
        } else {
            jdbc.update("""
                    update slx_teacher_certification set real_name = ?, id_no_cipher = ?, id_no_mask = ?, id_no_hash = ?,
                        id_files_json = ?, live_result_json = ?, realname_status = 'pending', update_time = now(3)
                    where tenant_id = ? and id = ?
                    """,
                name, phoneCrypto.encrypt(idNumber), AppMeService.maskIdNumber(idNumber), phoneCrypto.hmac(idNumber),
                toJson(idFiles), toJson(live), TENANT, AppView.longVal(cert.get("id")));
        }
        return ack("实名认证资料已提交");
    }

    /**
     * API-APP-TCH-007：提交学历认证（证书原件文件、证书编号、发证时间）。
     *
     * <p>certificateType 在 slx_teacher_certification 无对应物理列（契约 nullable），当前不落库。</p>
     */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> submitEducation(long userId, Map<String, Object> body) {
        requireEducator(userId);
        Long certificateFileId = AppView.longVal(body.get("certificateFileId"));
        if (certificateFileId == null) {
            throw new ServiceException("请上传学历证书原件照片", 400);
        }
        String certificateNumber = requireText(body.get("certificateNumber"), "证书编号", 64);
        LocalDate issueDate = parseDate(body.get("issueDate"), "issueDate");
        if (issueDate == null) {
            throw new ServiceException("请填写发证时间", 400);
        }
        if (issueDate.isAfter(LocalDate.now())) {
            throw new ServiceException("发证时间不能晚于当前日期", 400);
        }
        optionalText(body.get("certificateType"), "证书类型", 50);

        Map<String, Object> cert = latestCert(userId);
        String certStatus = cert == null ? "NONE" : normalizeStatus(cert.get("status"), "NONE");
        if ("APPROVED".equals(certStatus)) {
            throw new ServiceException("已完成教师认证，无需重复提交学历认证", 400);
        }
        if ("PENDING".equals(certStatus)) {
            throw new ServiceException("老师认证审核中，请耐心等待", 400);
        }
        if (cert == null) {
            jdbc.update("""
                    insert into slx_teacher_certification (id, tenant_id, user_id, status, realname_status, education_status,
                        education_cert_no, education_file_id, issue_date, create_time, update_time)
                    values (?, ?, ?, 'draft', 'none', 'pending', ?, ?, ?, now(3), now(3))
                    """,
                IdWorker.getId(), TENANT, userId, certificateNumber, certificateFileId, Date.valueOf(issueDate));
        } else {
            jdbc.update("""
                    update slx_teacher_certification set education_status = 'pending', education_cert_no = ?,
                        education_file_id = ?, issue_date = ?, update_time = now(3)
                    where tenant_id = ? and id = ?
                    """,
                certificateNumber, certificateFileId, Date.valueOf(issueDate), TENANT, AppView.longVal(cert.get("id")));
        }
        return ack("学历认证资料已提交");
    }

    // ---------------------------------------------------------------- offer 墙

    /** API-APP-TCH-008：老师 offer 墙（含审核状态，仅已认证老师）。 */
    public Map<String, Object> offers(long userId, String cursor, Integer limit) {
        requireVerifiedTeacher(userId);
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        Integer total = jdbc.queryForObject(
            "select count(*) from slx_offer_wall_item where tenant_id = ? and teacher_id = ?", Integer.class, TENANT, userId);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_offer_wall_item where tenant_id = ? and teacher_id = ? "
                + "order by create_time desc, id desc limit ? offset ?", TENANT, userId, size + 1, offset);
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(offerItem(row));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("nextCursor", hasMore ? String.valueOf(offset + size) : null);
        out.put("hasMore", hasMore);
        out.put("total", total == null ? 0 : total);
        return out;
    }

    /** API-APP-TCH-009：上传 offer 墙条目（送审，status=pending）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createOffer(long userId, Map<String, Object> body) {
        requireVerifiedTeacher(userId);
        String universityName = requireText(body.get("universityName"), "院校名称", 150);
        Integer offerCount = AppView.intVal(body.get("offerCount"));
        if (offerCount == null || offerCount < 1 || offerCount > 9999) {
            throw new ServiceException("offer 数量不合法（1-9999）", 400);
        }
        Integer admissionYear = AppView.intVal(body.get("admissionYear"));
        int maxYear = Year.now().getValue() + 1;
        if (admissionYear == null || admissionYear < 2000 || admissionYear > maxYear) {
            throw new ServiceException("录取年份不合法（2000-" + maxYear + "）", 400);
        }
        Long imageFileId = AppView.longVal(body.get("imageFileId"));
        if (imageFileId == null) {
            throw new ServiceException("请上传 offer 截图", 400);
        }
        Long universityId = null;
        if (body.get("universityId") != null && !String.valueOf(body.get("universityId")).isBlank()) {
            universityId = AppView.longVal(body.get("universityId"));
            if (universityId == null) {
                throw new ServiceException("院校 ID 不合法", 400);
            }
            Integer exists = jdbc.queryForObject(
                "select count(*) from slx_university where tenant_id = ? and id = ?", Integer.class, TENANT, universityId);
            if (exists == null || exists == 0) {
                throw new ServiceException("院校不存在", 400);
            }
        }
        long offerId = IdWorker.getId();
        jdbc.update("""
                insert into slx_offer_wall_item (id, tenant_id, teacher_id, university_id, university_name, offer_count,
                    admission_year, proof_file_id, status, create_time, update_time)
                values (?, ?, ?, ?, ?, ?, ?, ?, 'pending', now(3), now(3))
                """,
            offerId, TENANT, userId, universityId, universityName, offerCount, admissionYear, imageFileId);
        Map<String, Object> row = jdbc.queryForMap(
            "select * from slx_offer_wall_item where tenant_id = ? and id = ?", TENANT, offerId);
        return offerItem(row);
    }

    /** API-APP-TCH-010：删除自己的 offer 墙条目（待审核 / 已驳回可删；已通过须由平台下架）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> deleteOffer(long userId, long offerId) {
        requireVerifiedTeacher(userId);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_offer_wall_item where tenant_id = ? and id = ? and teacher_id = ?", TENANT, offerId, userId);
        if (rows.isEmpty()) {
            throw new ServiceException("offer 条目不存在", 404);
        }
        String status = normalizeStatus(rows.get(0).get("status"), "PENDING");
        if ("APPROVED".equals(status)) {
            throw new ServiceException("已通过审核的 offer 条目不可自行删除，如需下架请联系平台", 400);
        }
        jdbc.update("delete from slx_offer_wall_item where tenant_id = ? and id = ? and teacher_id = ?", TENANT, offerId, userId);
        return ack("已删除");
    }

    // ---------------------------------------------------------------- 内部

    private void requireEducator(long userId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select identity, status from slx_app_user where tenant_id = ? and id = ?", TENANT, userId);
        if (rows.isEmpty()) {
            throw new ServiceException("用户不存在或已注销", 401);
        }
        if (!"educator".equalsIgnoreCase(AppView.str(rows.get(0).get("identity")))) {
            throw new ServiceException("仅教育从业者可访问老师端", 40313);
        }
    }

    private void requireVerifiedTeacher(long userId) {
        requireEducator(userId);
        Map<String, Object> cert = latestCert(userId);
        if (cert == null || !"APPROVED".equals(normalizeStatus(cert.get("status"), "NONE"))) {
            throw new ServiceException("仅认证老师可访问该功能", 40313);
        }
    }

    private Map<String, Object> latestCert(long userId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_teacher_certification where tenant_id = ? and user_id = ? order by id desc limit 1",
            TENANT, userId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private Map<String, Object> profileRow(long userId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_teacher_profile where tenant_id = ? and user_id = ? order by id desc limit 1", TENANT, userId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private Map<String, Object> pendingChange(long userId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_teacher_profile_change where tenant_id = ? and teacher_id = ? and status = 'pending' "
                + "order by id desc limit 1", TENANT, userId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private void upsertPendingChange(long userId, List<String> changed, Map<String, Object> before,
                                     Map<String, Object> after) {
        Map<String, Object> existing = pendingChange(userId);
        String changedJson = toJson(changed);
        String beforeJson = toJson(before);
        String afterJson = toJson(after);
        if (existing == null) {
            jdbc.update("""
                    insert into slx_teacher_profile_change (id, tenant_id, teacher_id, changed_fields, before_json,
                        after_json, status, create_time, update_time)
                    values (?, ?, ?, ?, ?, ?, 'pending', now(3), now(3))
                    """,
                IdWorker.getId(), TENANT, userId, changedJson, beforeJson, afterJson);
        } else {
            jdbc.update("""
                    update slx_teacher_profile_change set changed_fields = ?, before_json = ?, after_json = ?,
                        update_time = now(3)
                    where tenant_id = ? and id = ?
                    """,
                changedJson, beforeJson, afterJson, TENANT, AppView.longVal(existing.get("id")));
        }
    }

    private Map<String, Object> profileView(Map<String, Object> row) {
        Integer startYear = AppView.intVal(row.get("work_start_year"));
        Integer years = startYear == null ? null : Math.max(0, Year.now().getValue() - startYear);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("realName", AppView.str(row.get("real_name")));
        out.put("education", AppView.str(row.get("education_experience")));
        out.put("city", AppView.str(row.get("city")));
        out.put("email", AppView.str(row.get("email")));
        out.put("yearsOfExperience", years);
        out.put("titles", AppView.stringList(row.get("title_codes")));
        out.put("expertiseStages", AppView.stringList(row.get("expert_stages")));
        out.put("expertiseUniversities", AppView.stringList(row.get("expert_universities")));
        out.put("expertiseBusiness", AppView.stringList(row.get("expert_business")));
        out.put("intro", AppView.str(row.get("intro")));
        return out;
    }

    /** 待审变更单 after_json → TeacherSelfProfile 视图。 */
    private Map<String, Object> snapshotView(Map<String, Object> snapshot) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("realName", AppView.str(snapshot.get("realName")));
        out.put("education", AppView.str(snapshot.get("education")));
        out.put("city", AppView.str(snapshot.get("city")));
        out.put("email", AppView.str(snapshot.get("email")));
        out.put("yearsOfExperience", AppView.intVal(snapshot.get("yearsOfExperience")));
        out.put("titles", AppView.stringList(snapshot.get("titles")));
        out.put("expertiseStages", AppView.stringList(snapshot.get("expertiseStages")));
        out.put("expertiseUniversities", AppView.stringList(snapshot.get("expertiseUniversities")));
        out.put("expertiseBusiness", AppView.stringList(snapshot.get("expertiseBusiness")));
        out.put("intro", AppView.str(snapshot.get("intro")));
        return out;
    }

    private Map<String, Object> emptyProfileView() {
        return snapshotView(new LinkedHashMap<>());
    }

    private Map<String, Object> offerItem(Map<String, Object> row) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("offerId", String.valueOf(AppView.longVal(row.get("id"))));
        item.put("universityId", row.get("university_id") == null ? null : String.valueOf(AppView.longVal(row.get("university_id"))));
        item.put("universityName", AppView.str(row.get("university_name")));
        item.put("offerCount", AppView.intVal(row.get("offer_count")));
        item.put("admissionYear", AppView.intVal(row.get("admission_year")));
        item.put("imageUrl", fileUrlResolver.url(row.get("proof_file_id"), true));
        item.put("status", normalizeStatus(row.get("status"), "PENDING"));
        item.put("rejectReason", row.get("reject_reason"));
        return item;
    }

    private Map<String, Object> ack(String message) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("message", message);
        return out;
    }

    private static String normalizeStatus(Object value, String fallback) {
        String s = AppView.upper(value);
        return s == null || s.isBlank() ? fallback : s;
    }

    private static boolean notBlank(Object v) {
        return v != null && !String.valueOf(v).trim().isEmpty();
    }

    private static String requireText(Object raw, String label, int max) {
        String text = raw == null ? "" : String.valueOf(raw).trim();
        if (text.isEmpty()) {
            throw new ServiceException("请填写" + label, 400);
        }
        if (text.length() > max) {
            throw new ServiceException(label + "不能超过 " + max + " 个字符", 400);
        }
        return text;
    }

    private static String optionalText(Object raw, String label, int max) {
        if (raw == null) {
            return null;
        }
        String text = String.valueOf(raw).trim();
        if (text.isEmpty()) {
            return null;
        }
        if (text.length() > max) {
            throw new ServiceException(label + "不能超过 " + max + " 个字符", 400);
        }
        return text;
    }

    private static Integer optionalInt(Object raw, String label) {
        if (raw == null || String.valueOf(raw).isBlank()) {
            return null;
        }
        Integer value = AppView.intVal(raw);
        if (value == null) {
            throw new ServiceException(label + "必须为整数", 400);
        }
        return value;
    }

    private static List<String> optionalList(Object raw, String label, int maxCount, int maxItemLength) {
        if (raw != null && !(raw instanceof List<?>)) {
            throw new ServiceException(label + "必须为字符串数组", 400);
        }
        List<String> rawList = AppView.stringList(raw);
        Set<String> seen = new LinkedHashSet<>();
        for (String item : rawList) {
            String t = item == null ? "" : item.trim();
            if (t.isEmpty()) {
                continue;
            }
            if (t.length() > maxItemLength) {
                throw new ServiceException(label + "单个选项不能超过 " + maxItemLength + " 个字符", 400);
            }
            seen.add(t);
        }
        if (seen.size() > maxCount) {
            throw new ServiceException(label + "最多选择 " + maxCount + " 个", 400);
        }
        return new ArrayList<>(seen);
    }

    private static LocalDate parseDate(Object value, String field) {
        if (value == null || String.valueOf(value).isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(String.valueOf(value).trim());
        } catch (DateTimeParseException e) {
            throw new ServiceException(field + " 日期格式应为 yyyy-MM-dd", 400);
        }
    }

    private static String toJson(Object value) {
        try {
            return AppView.mapper().writeValueAsString(value);
        } catch (Exception e) {
            throw new ServiceException("资料序列化失败", 500);
        }
    }

    private static boolean isTrue(Object value) {
        if (value instanceof Boolean b) {
            return b;
        }
        return value != null && "true".equalsIgnoreCase(String.valueOf(value).trim());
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