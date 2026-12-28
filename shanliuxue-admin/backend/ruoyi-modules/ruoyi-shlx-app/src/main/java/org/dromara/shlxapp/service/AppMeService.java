package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.redis.utils.RedisUtils;
import org.dromara.shlxapp.auth.AppAuthService;
import org.dromara.shlxapp.auth.AppPasswordHasher;
import org.dromara.shlxapp.support.AppView;
import org.dromara.system.service.ShlxPhoneCrypto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * App「我的」服务：个人资料（API-APP-ME-002）、身份选择/切换（API-APP-ME-003）、
 * 我的首页聚合（API-APP-ME-001）、账号与隐私设置（API-APP-ME-004/005）、
 * 学生实名认证（API-APP-CERT-001/002/003）。
 */
@Service
@RequiredArgsConstructor
public class AppMeService {

    private static final String TENANT = "000000";
    private static final Set<String> IDENTITIES = Set.of(
        "HIGH_SCHOOL", "UNDERGRADUATE", "OVERSEAS_STUDENT", "EMPLOYED", "OTHER", "EDUCATOR");
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern ID_NUMBER = Pattern.compile("^\\d{17}[\\dXx]$");
    private static final String IDEM_PREFIX = "shlx:app:idem:student-cert:";
    private static final String REMEMBER_LOGIN_PREFIX = "shlx:app:settings:remember-login:";
    private static final String SMS_CODE_PREFIX = "shlx:app:sms:code:";
    private static final String SMS_LIMIT_PREFIX = "shlx:app:sms:limit:";
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1\\d{10}$");
    private static final Pattern PAYMENT_PASSWORD_PATTERN = Pattern.compile("^\\d{6}$");

    private final JdbcTemplate jdbc;
    private final AppAuthService authService;
    private final AppMessageService messageService;
    private final ShlxPhoneCrypto phoneCrypto;
    private final AppPointsService pointsService;

    // ---------------------------------------------------------------- 我的 / 资料

    /** API-APP-ME-002：编辑个人资料（昵称/头像/签名/邮箱），返回最新 UserSummary。 */
    public Map<String, Object> updateProfile(long userId, Map<String, Object> body) {
        List<String> sets = new ArrayList<>();
        List<Object> args = new ArrayList<>();
        Object raw;
        if ((raw = body.get("nickname")) != null) {
            String nickname = String.valueOf(raw).trim();
            if (nickname.isEmpty()) {
                throw new ServiceException("昵称不能为空", 400);
            }
            if (nickname.length() > 32) {
                throw new ServiceException("昵称不能超过 32 个字符", 400);
            }
            sets.add("nickname = ?");
            args.add(nickname);
        } else if (body.containsKey("nickname")) {
            throw new ServiceException("昵称不能为空", 400);
        }
        if (body.containsKey("avatarFileId")) {
            Object avatar = body.get("avatarFileId");
            if (avatar == null || String.valueOf(avatar).isBlank()) {
                sets.add("avatar_file_id = null");
            } else {
                Long fileId = AppView.longVal(avatar);
                if (fileId == null) {
                    throw new ServiceException("头像文件 ID 不合法", 400);
                }
                sets.add("avatar_file_id = ?");
                args.add(fileId);
            }
        }
        if (body.containsKey("bio")) {
            Object bioRaw = body.get("bio");
            if (bioRaw == null || String.valueOf(bioRaw).isBlank()) {
                sets.add("signature = null");
            } else {
                String bio = String.valueOf(bioRaw).trim();
                if (bio.length() > 255) {
                    throw new ServiceException("签名不能超过 255 个字符", 400);
                }
                sets.add("signature = ?");
                args.add(bio);
            }
        }
        if (body.containsKey("email")) {
            Object emailRaw = body.get("email");
            if (emailRaw == null || String.valueOf(emailRaw).isBlank()) {
                sets.add("email = null");
            } else {
                String email = String.valueOf(emailRaw).trim();
                if (email.length() > 100 || !EMAIL.matcher(email).matches()) {
                    throw new ServiceException("邮箱格式不正确", 400);
                }
                sets.add("email = ?");
                args.add(email);
            }
        }
        if (!sets.isEmpty()) {
            sets.add("update_time = now(3)");
            args.add(TENANT);
            args.add(userId);
            jdbc.update("update slx_app_user set " + String.join(", ", sets) + " where tenant_id = ? and id = ?", args.toArray());
        }
        return authService.loadUserSummary(userId);
    }

    /** API-APP-ME-003：首次选择或切换身份（六选一，必须 confirm=true；切换不清空用户数据）。 */
    public Map<String, Object> changeIdentity(long userId, Map<String, Object> body) {
        String identity = AppView.upper(body.get("identity"));
        if (identity == null || !IDENTITIES.contains(identity)) {
            throw new ServiceException("身份类型不合法", 400);
        }
        if (!isTrue(body.get("confirm"))) {
            throw new ServiceException("请确认切换身份", 400);
        }
        jdbc.update("update slx_app_user set identity = ?, update_time = now(3) where tenant_id = ? and id = ?",
            identity.toLowerCase(Locale.ROOT), TENANT, userId);
        return authService.loadUserSummary(userId);
    }

    /**
     * API-APP-ME-001：我的首页聚合（资料、未读数、积分、认证状态、功能开关）。
     * 积分块复用 POINTS-001 口径（7 日签到奖励状态 + 每日任务）。
     */
    public Map<String, Object> summary(long userId) {
        Map<String, Object> user = authService.loadUserSummary(userId);
        Map<String, Object> unread = messageService.unreadSummary(userId);
        Map<String, Object> points = pointsService.summary(userId);

        List<Map<String, Object>> rows = jdbc.queryForList(
            "select cert_status from slx_app_user where tenant_id = ? and id = ?", TENANT, userId);
        String certStatus = "NONE";
        if (!rows.isEmpty()) {
            String cs = AppView.upper(rows.get(0).get("cert_status"));
            certStatus = cs == null || cs.isBlank() ? "NONE" : cs;
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("user", user);
        out.put("unreadCount", unread.get("total"));
        out.put("points", points);
        out.put("studentCertStatus", certStatus);
        out.put("features", authService.loadFeatureSwitches());
        return out;
    }

    /** API-APP-ME-006：账号注销申请（二次确认 + 7 天冷静期；冷静期内登录自动撤销）。 */
    public Map<String, Object> applyDeletion(long userId, Map<String, Object> body) {
        if (!isTrue(body.get("confirm"))) {
            throw new ServiceException("请二次确认后再提交注销申请", 400);
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select deletion_status, deletion_effective_at from slx_app_user where tenant_id = ? and id = ?", TENANT, userId);
        if (rows.isEmpty()) {
            throw new ServiceException("用户不存在或已注销", 401);
        }
        String status = AppView.str(rows.get(0).get("deletion_status"));
        Object existingEffective = rows.get(0).get("deletion_effective_at");
        if ("pending".equalsIgnoreCase(status) && existingEffective != null) {
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("scheduledDeletionAt", AppView.iso(existingEffective));
            out.put("coolingOffDays", 7);
            return out;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime effective = now.plusDays(7);
        jdbc.update("""
                update slx_app_user set deletion_status = 'pending', deletion_apply_at = ?, deletion_effective_at = ?,
                    update_time = ?
                where tenant_id = ? and id = ?
                """, now, effective, now, TENANT, userId);
        String reason = body.get("reason") == null ? null : String.valueOf(body.get("reason")).trim();
        if (reason != null && reason.length() > 255) {
            reason = reason.substring(0, 255);
        }
        jdbc.update("""
                insert into slx_user_status_log (id, tenant_id, user_id, action, reason, start_at, end_at, operator_id,
                    create_time, update_time)
                values (?, ?, ?, 'DELETION_APPLY', ?, ?, ?, ?, now(3), now(3))
                """, com.baomidou.mybatisplus.core.toolkit.IdWorker.getId(), TENANT, userId, reason, now, effective, userId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("scheduledDeletionAt", AppView.iso(effective));
        out.put("coolingOffDays", 7);
        return out;
    }

    /** API-APP-ME-012：设置/修改支付密码（6 位数字；已设置时须先验原密码）。 */
    public Map<String, Object> setPaymentPassword(long userId, Map<String, Object> body) {
        String newPassword = AppView.str(body.get("newPassword"));
        String confirmPassword = AppView.str(body.get("confirmPassword"));
        validatePaymentPassword(newPassword, "支付密码");
        if (!newPassword.equals(confirmPassword)) {
            throw new ServiceException("两次输入的支付密码不一致", 400);
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select payment_password_set, payment_password_hash from slx_app_user where tenant_id = ? and id = ?",
            TENANT, userId);
        if (rows.isEmpty()) {
            throw new ServiceException("用户不存在或已注销", 401);
        }
        String stored = AppView.str(rows.get(0).get("payment_password_hash"));
        Integer flag = AppView.intVal(rows.get(0).get("payment_password_set"));
        boolean alreadySet = (stored != null && !stored.isBlank()) || (flag != null && flag == 1);
        if (alreadySet) {
            String oldPassword = AppView.str(body.get("oldPassword"));
            if (oldPassword == null || oldPassword.isBlank()) {
                throw new ServiceException("请输入原支付密码", 400);
            }
            if (stored == null || !AppPasswordHasher.matches(oldPassword, stored)) {
                throw new ServiceException("原支付密码不正确", 40030);
            }
            if (oldPassword.equals(newPassword)) {
                throw new ServiceException("新支付密码不能与原支付密码相同", 400);
            }
        }
        jdbc.update("""
                update slx_app_user set payment_password_hash = ?, payment_password_set = 1, update_time = now(3)
                where tenant_id = ? and id = ?
                """, AppPasswordHasher.hash(newPassword), TENANT, userId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("message", alreadySet ? "支付密码修改成功" : "支付密码设置成功");
        return out;
    }

    /** API-APP-ME-013：支付密码找回（校验当前账号绑定手机号 + 短信验证码后重置）。 */
    public Map<String, Object> resetPaymentPassword(long userId, Map<String, Object> body) {
        String phone = body.get("phone") == null ? "" : String.valueOf(body.get("phone")).trim();
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new ServiceException("手机号格式不正确", 400);
        }
        String code = AppView.str(body.get("code"));
        String newPassword = AppView.str(body.get("newPassword"));
        String confirmPassword = AppView.str(body.get("confirmPassword"));
        validatePaymentPassword(newPassword, "支付密码");
        if (!newPassword.equals(confirmPassword)) {
            throw new ServiceException("两次输入的支付密码不一致", 400);
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select phone_hash from slx_app_user where tenant_id = ? and id = ?", TENANT, userId);
        if (rows.isEmpty()) {
            throw new ServiceException("用户不存在或已注销", 401);
        }
        String phoneHash = phoneCrypto.hmac(phone);
        if (!phoneHash.equals(AppView.str(rows.get(0).get("phone_hash")))) {
            throw new ServiceException("手机号与当前账号不一致", 400);
        }
        String cached = null;
        String usedKey = null;
        for (String scene : new String[]{"PAY_RESET", "RESET", "LOGIN"}) {
            String key = SMS_CODE_PREFIX + scene + ":" + phone;
            String val = RedisUtils.getCacheObject(key);
            if (val != null) {
                cached = val;
                usedKey = key;
                break;
            }
        }
        if (cached == null) {
            throw new ServiceException("验证码已过期，请重新获取", 40021);
        }
        if (code == null || !cached.equals(code.trim())) {
            throw new ServiceException("验证码错误", 40022);
        }
        RedisUtils.deleteObject(usedKey);
        RedisUtils.deleteObject(SMS_LIMIT_PREFIX + phone);
        jdbc.update("""
                update slx_app_user set payment_password_hash = ?, payment_password_set = 1, update_time = now(3)
                where tenant_id = ? and id = ?
                """, AppPasswordHasher.hash(newPassword), TENANT, userId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("message", "支付密码重置成功");
        return out;
    }

    private static void validatePaymentPassword(String password, String label) {
        if (password == null || !PAYMENT_PASSWORD_PATTERN.matcher(password).matches()) {
            throw new ServiceException(label + "须为 6 位数字", 400);
        }
    }

    /** API-APP-ME-004：账号/隐私/支付设置。 */
    public Map<String, Object> settings(long userId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select recommend_switch, payment_password_set, phone_mask, email from slx_app_user where tenant_id = ? and id = ?",
            TENANT, userId);
        if (rows.isEmpty()) {
            throw new ServiceException("用户不存在或已注销", 401);
        }
        Map<String, Object> row = rows.get(0);
        Integer recommend = AppView.intVal(row.get("recommend_switch"));
        Integer payPwd = AppView.intVal(row.get("payment_password_set"));
        Boolean remember = RedisUtils.getCacheObject(REMEMBER_LOGIN_PREFIX + userId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("personalizationEnabled", recommend == null || recommend == 1);
        out.put("rememberLogin", remember == null || remember);
        out.put("paymentPasswordSet", payPwd != null && payPwd == 1);
        out.put("phoneMasked", AppView.str(row.get("phone_mask")));
        out.put("email", AppView.str(row.get("email")));
        return out;
    }

    /** API-APP-ME-005：更新隐私设置（个性化推荐开关写 slx_app_user.recommend_switch；记住登录存 Redis 会话偏好）。 */
    public Map<String, Object> updateSettings(long userId, Map<String, Object> body) {
        if (body.containsKey("personalizationEnabled")) {
            boolean enabled = isTrue(body.get("personalizationEnabled"));
            jdbc.update("update slx_app_user set recommend_switch = ?, update_time = now(3) where tenant_id = ? and id = ?",
                enabled ? 1 : 0, TENANT, userId);
        }
        if (body.containsKey("rememberLogin")) {
            RedisUtils.setCacheObject(REMEMBER_LOGIN_PREFIX + userId, isTrue(body.get("rememberLogin")), Duration.ofDays(30));
        }
        return settings(userId);
    }

    // ---------------------------------------------------------------- 学生实名认证

    /** API-APP-CERT-001：学生实名认证状态。 */
    public Map<String, Object> certificationStatus(long userId) {
        List<Map<String, Object>> users = jdbc.queryForList(
            "select cert_status from slx_app_user where tenant_id = ? and id = ?", TENANT, userId);
        if (users.isEmpty()) {
            throw new ServiceException("用户不存在或已注销", 401);
        }
        String status = AppView.upper(users.get(0).get("cert_status"));
        if (status == null || status.isBlank()) {
            status = "NONE";
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_student_certification where tenant_id = ? and user_id = ? order by id desc limit 1",
            TENANT, userId);
        if (rows.isEmpty()) {
            if (!"NONE".equals(status)) {
                // 兼容种子数据：用户状态已通过但无证件记录时，只返回状态本身
                return baseStatus(status);
            }
            return baseStatus("NONE");
        }
        Map<String, Object> row = rows.get(0);
        if ("NONE".equals(status)) {
            String rowStatus = AppView.upper(row.get("status"));
            status = rowStatus == null ? "NONE" : rowStatus;
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("status", status);
        out.put("rejectReason", row.get("reject_reason"));
        out.put("submittedAt", AppView.iso(row.get("create_time")));
        out.put("reviewedAt", AppView.iso(row.get("reviewed_at")));
        out.put("nameMasked", maskName(AppView.str(row.get("real_name"))));
        out.put("idNoMasked", AppView.str(row.get("id_no_mask")));
        // slx_student_certification 暂未落 id_valid_until 物理列（RF-06 / DATA-001 1.2.0 待落库），此字段返回 null
        out.put("validUntil", null);
        return out;
    }

    private Map<String, Object> baseStatus(String status) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("status", status);
        out.put("rejectReason", null);
        out.put("submittedAt", null);
        out.put("reviewedAt", null);
        out.put("nameMasked", null);
        out.put("idNoMasked", null);
        out.put("validUntil", null);
        return out;
    }

    /**
     * API-APP-CERT-002：提交学生实名认证（需携带 Idempotency-Key 请求头，同一 key 重放返回首次结果）。
     * 提交后状态置为 PENDING 并写入站内信；被驳回后允许重提（attempt_no 递增）。
     */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> submitCertification(long userId, String idemKey, Map<String, Object> body) {
        if (idemKey == null || idemKey.isBlank()) {
            throw new ServiceException("缺少 Idempotency-Key 请求头", 400);
        }
        String cacheKey = IDEM_PREFIX + userId + ":" + idemKey.trim();
        Object cached = RedisUtils.getCacheObject(cacheKey);
        if (cached != null) {
            try {
                return AppView.mapper().readValue(String.valueOf(cached), new TypeReference<LinkedHashMap<String, Object>>() {
                });
            } catch (Exception ignored) {
                // 缓存内容异常时按新请求处理
            }
        }

        String name = body.get("name") == null ? "" : String.valueOf(body.get("name")).trim();
        if (name.isEmpty()) {
            throw new ServiceException("请填写真实姓名", 400);
        }
        if (name.length() > 50) {
            throw new ServiceException("姓名不能超过 50 个字符", 400);
        }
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

        List<Map<String, Object>> users = jdbc.queryForList(
            "select cert_status from slx_app_user where tenant_id = ? and id = ?", TENANT, userId);
        if (users.isEmpty()) {
            throw new ServiceException("用户不存在或已注销", 401);
        }
        String current = AppView.upper(users.get(0).get("cert_status"));
        if ("APPROVED".equals(current)) {
            throw new ServiceException("已完成实名认证，无需重复提交", 400);
        }
        if ("PENDING".equals(current)) {
            throw new ServiceException("实名认证审核中，请耐心等待", 400);
        }
        Integer attempts = jdbc.queryForObject(
            "select count(*) from slx_student_certification where tenant_id = ? and user_id = ?", Integer.class, TENANT, userId);
        int attemptNo = (attempts == null ? 0 : attempts) + 1;

        long certId = IdWorker.getId();
        Map<String, Object> ocrJson = new LinkedHashMap<>();
        ocrJson.put("validFrom", validFrom == null ? null : validFrom.toString());
        ocrJson.put("validUntil", validUntil == null ? null : validUntil.toString());
        ocrJson.put("ocrConfirmed", true);
        ocrJson.put("source", "app");
        String ocrJsonText;
        try {
            ocrJsonText = AppView.mapper().writeValueAsString(ocrJson);
        } catch (Exception e) {
            throw new ServiceException("认证资料序列化失败", 500);
        }
        LocalDateTime now = LocalDateTime.now();
        now = now.withNano((now.getNano() / 1_000_000) * 1_000_000); // 与 datetime(3) 精度对齐，保证提交返回值与状态查询一致
        jdbc.update("""
                insert into slx_student_certification (id, tenant_id, user_id, real_name, id_no_cipher, id_no_mask, id_no_hash,
                    id_front_file_id, id_back_file_id, ocr_result_json, status, attempt_no, create_time, update_time)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'pending', ?, now(3), now(3))
                """,
            certId, TENANT, userId, name, phoneCrypto.encrypt(idNumber), maskIdNumber(idNumber), phoneCrypto.hmac(idNumber),
            frontFileId, backFileId, ocrJsonText, attemptNo);
        jdbc.update("update slx_app_user set cert_status = 'pending', update_time = now(3) where tenant_id = ? and id = ?",
            TENANT, userId);
        messageService.send(userId, "CERT_SUBMITTED", "SYSTEM", "实名认证已提交",
            "平台将在 1 个工作日内完成审核", "你的实名认证资料已提交，审核结果将通过消息通知你。", "STUDENT_CERT", certId);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("status", "PENDING");
        out.put("submittedAt", AppView.iso(now));
        try {
            RedisUtils.setCacheObject(cacheKey, AppView.mapper().writeValueAsString(out), Duration.ofHours(24));
        } catch (Exception ignored) {
            // 幂等缓存失败不影响本次提交结果
        }
        return out;
    }

    /**
     * API-APP-CERT-003：身份证 OCR 预填。
     *
     * <p>本环境未接入 OCR 供应商，接口按契约返回明确错误（客户端改走手动填写），不伪造识别结果。</p>
     */
    public Map<String, Object> ocr(long userId, Map<String, Object> body) {
        Long fileId = AppView.longVal(body.get("fileId"));
        String side = AppView.upper(body.get("side"));
        if (fileId == null) {
            throw new ServiceException("请先上传身份证照片", 400);
        }
        if (!"FRONT".equals(side) && !"BACK".equals(side)) {
            throw new ServiceException("身份证面别不合法", 400);
        }
        throw new ServiceException("OCR 服务未接入，请手动填写证件信息", 50301);
    }

    // ---------------------------------------------------------------- 工具

    private static boolean isTrue(Object value) {
        if (value instanceof Boolean b) {
            return b;
        }
        return value != null && "true".equalsIgnoreCase(String.valueOf(value).trim());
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

    private static LocalDate toLocalDate(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDate d) {
            return d;
        }
        if (value instanceof java.sql.Date d) {
            return d.toLocalDate();
        }
        if (value instanceof LocalDateTime dt) {
            return dt.toLocalDate();
        }
        try {
            return LocalDate.parse(String.valueOf(value).substring(0, 10));
        } catch (Exception e) {
            return null;
        }
    }

    /** 证件号掩码：保留前 3 位与后 4 位，中间以 * 填充。 */
    public static String maskIdNumber(String idNumber) {
        if (idNumber == null || idNumber.length() < 8) {
            return "****";
        }
        int middle = idNumber.length() - 7;
        return idNumber.substring(0, 3) + "*".repeat(middle) + idNumber.substring(idNumber.length() - 4);
    }

    /** 姓名掩码：保留首字，其余以 * 填充（如「林同学」→「林**」）。 */
    public static String maskName(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        String trimmed = name.trim();
        if (trimmed.length() == 1) {
            return "*";
        }
        return trimmed.charAt(0) + "*".repeat(trimmed.length() - 1);
    }
}