package org.dromara.shlxapp.auth;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.redis.utils.RedisUtils;
import org.dromara.shlxapp.service.AppFileUrlResolver;
import org.dromara.shlxapp.service.AppMessageService;
import org.dromara.shlxapp.support.AppView;
import org.dromara.system.service.ShlxPhoneCrypto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * App 登录/引导服务（API-APP-AUTH-001..008、API-APP-CONFIG-001）。
 *
 * <p>登录方式：短信验证码（开发/测试固定码）、账号密码、一键登录（开发模拟适配器，carrierToken 取
 * {@code mock-手机号} 或 Redis 键 {@code shlx:app:oneclick:<token>}）；找回密码校验短信后重置并直接登录。
 * 登录成功统一：access/refresh 令牌、协议同意留痕（传入时）、冷静期内再次登录自动撤销注销。</p>
 */
@Service
@RequiredArgsConstructor
public class AppAuthService {

    public static final String TENANT = "000000";
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1\\d{10}$");
    private static final String SMS_CODE_PREFIX = "shlx:app:sms:code:";
    private static final String SMS_LIMIT_PREFIX = "shlx:app:sms:limit:";
    private static final String REFRESH_PREFIX = "shlx:app:refresh:";
    private static final String ONECLICK_PREFIX = "shlx:app:oneclick:";

    private final JdbcTemplate jdbc;
    private final ShlxPhoneCrypto phoneCrypto;
    private final AppMessageService messageService;
    private final AppFileUrlResolver fileUrlResolver;

    @Value("${shlx.app.sms.fixed-code:123456}")
    private String fixedCode;
    @Value("${shlx.app.sms.code-ttl-seconds:300}")
    private long codeTtlSeconds;
    @Value("${shlx.app.sms.resend-interval-seconds:60}")
    private long resendIntervalSeconds;
    @Value("${shlx.app.token.access-timeout-seconds:604800}")
    private long accessTimeoutSeconds;
    @Value("${shlx.app.token.refresh-timeout-seconds:2592000}")
    private long refreshTimeoutSeconds;

    /** API-APP-AUTH-001：发送短信验证码（开发/测试固定码 123456，60s 重发间隔，300s 有效）。 */
    public Map<String, Object> sendSmsCode(String phone, String scene) {
        validatePhone(phone);
        String useScene = (scene == null || scene.isBlank()) ? "LOGIN" : scene.trim().toUpperCase();
        String limitKey = SMS_LIMIT_PREFIX + phone;
        if (RedisUtils.getCacheObject(limitKey) != null) {
            throw new ServiceException("验证码发送过于频繁，请稍后再试", 42901);
        }
        RedisUtils.setCacheObject(SMS_CODE_PREFIX + useScene + ":" + phone, fixedCode, Duration.ofSeconds(codeTtlSeconds));
        RedisUtils.setCacheObject(limitKey, "1", Duration.ofSeconds(resendIntervalSeconds));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("expiresInSeconds", (int) codeTtlSeconds);
        out.put("resendAfterSeconds", (int) resendIntervalSeconds);
        return out;
    }

    /** API-APP-AUTH-002：手机号验证码登录（未注册自动创建账号，协议必须已同意并留痕）。 */
    public Map<String, Object> smsLogin(String phone, String code, List<String> agreementVersionIds,
                                        String clientIp, String userAgent) {
        validatePhone(phone);
        String key = SMS_CODE_PREFIX + "LOGIN:" + phone;
        String cached = RedisUtils.getCacheObject(key);
        if (cached == null) {
            throw new ServiceException("验证码已过期，请重新获取", 40021);
        }
        if (code == null || !cached.equals(code.trim())) {
            throw new ServiceException("验证码错误", 40022);
        }
        List<Map<String, Object>> agreements = requireAgreements(agreementVersionIds);
        RedisUtils.deleteObject(key);
        RedisUtils.deleteObject(SMS_LIMIT_PREFIX + phone);

        long[] found = findOrCreateByPhone(phone, "app");
        long userId = found[0];
        boolean isNewUser = found[1] == 1;
        upsertConsents(userId, agreements, clientIp, userAgent);
        return loginEnvelope(userId, isNewUser);
    }

    /** API-APP-AUTH-003：账号（手机号）密码登录；协议同意可选，登录成功签发令牌。 */
    public Map<String, Object> passwordLogin(String account, String password, List<String> agreementVersionIds,
                                             String clientIp, String userAgent) {
        String acc = account == null ? "" : account.trim();
        if (acc.isEmpty() || password == null || password.isEmpty()) {
            throw new ServiceException("请输入账号和密码", 400);
        }
        if (!PHONE_PATTERN.matcher(acc).matches()) {
            throw new ServiceException("账号或密码错误", 40030);
        }
        String phoneHash = phoneCrypto.hmac(acc);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select id, status, login_password_hash from slx_app_user where tenant_id = ? and phone_hash = ? limit 1",
            TENANT, phoneHash);
        if (rows.isEmpty()) {
            throw new ServiceException("账号或密码错误", 40030);
        }
        Map<String, Object> row = rows.get(0);
        String stored = AppView.str(row.get("login_password_hash"));
        if (stored == null || stored.isBlank()) {
            throw new ServiceException("该账号尚未设置登录密码，请使用验证码登录", 40031);
        }
        if (!AppPasswordHasher.matches(password, stored)) {
            throw new ServiceException("账号或密码错误", 40030);
        }
        long userId = AppView.longVal(row.get("id"));
        ensureNotBanned(row);
        touchLogin(userId);
        if (agreementVersionIds != null && !agreementVersionIds.isEmpty()) {
            upsertConsents(userId, requireAgreements(agreementVersionIds), clientIp, userAgent);
        }
        return loginEnvelope(userId, false);
    }

    /**
     * API-APP-AUTH-004：一键登录（本机尚未接入运营商网关，采用开发模拟适配器）。
     *
     * <p>carrierToken 约定：{@code mock-<11位手机号>} 直接映射手机号；或先写入 Redis 键
     * {@code shlx:app:oneclick:<token>}（值为手机号，一次性消费）。凭证无效返回 40032。</p>
     */
    public Map<String, Object> oneClickLogin(String carrierToken, List<String> agreementVersionIds,
                                             String clientIp, String userAgent) {
        String token = carrierToken == null ? "" : carrierToken.trim();
        if (token.isEmpty()) {
            throw new ServiceException("一键登录凭证无效或已过期", 40032);
        }
        String phone = null;
        if (token.startsWith("mock-") && PHONE_PATTERN.matcher(token.substring(5)).matches()) {
            phone = token.substring(5);
        } else {
            Object cachedObj = RedisUtils.getCacheObject(ONECLICK_PREFIX + token);
            if (cachedObj != null) {
                String cached = String.valueOf(cachedObj).trim();
                if (PHONE_PATTERN.matcher(cached).matches()) {
                    phone = cached;
                    RedisUtils.deleteObject(ONECLICK_PREFIX + token);
                }
            }
        }
        if (phone == null) {
            throw new ServiceException("一键登录凭证无效或已过期，请使用手机号登录", 40032);
        }
        List<Map<String, Object>> agreements = requireAgreements(agreementVersionIds);
        long[] found = findOrCreateByPhone(phone, "oneclick");
        long userId = found[0];
        boolean isNewUser = found[1] == 1;
        upsertConsents(userId, agreements, clientIp, userAgent);
        return loginEnvelope(userId, isNewUser);
    }

    /** API-APP-AUTH-005：忘记密码（短信校验后重置登录密码，并直接登录）。 */
    public Map<String, Object> passwordReset(String phone, String code, String newPassword, String confirmPassword) {
        validatePhone(phone);
        validatePassword(newPassword, "新密码");
        if (!newPassword.equals(confirmPassword)) {
            throw new ServiceException("两次输入的密码不一致", 400);
        }
        String cached = RedisUtils.getCacheObject(SMS_CODE_PREFIX + "RESET:" + phone);
        String usedKey = SMS_CODE_PREFIX + "RESET:" + phone;
        if (cached == null) {
            cached = RedisUtils.getCacheObject(SMS_CODE_PREFIX + "LOGIN:" + phone);
            usedKey = SMS_CODE_PREFIX + "LOGIN:" + phone;
        }
        if (cached == null) {
            throw new ServiceException("验证码已过期，请重新获取", 40021);
        }
        if (code == null || !cached.equals(code.trim())) {
            throw new ServiceException("验证码错误", 40022);
        }
        String phoneHash = phoneCrypto.hmac(phone);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select id, status from slx_app_user where tenant_id = ? and phone_hash = ? limit 1", TENANT, phoneHash);
        if (rows.isEmpty()) {
            throw new ServiceException("该手机号尚未注册，请先完成注册", 40025);
        }
        Map<String, Object> row = rows.get(0);
        ensureNotBanned(row);
        long userId = AppView.longVal(row.get("id"));
        jdbc.update("update slx_app_user set login_password_hash = ?, update_time = now(3) where tenant_id = ? and id = ?",
            AppPasswordHasher.hash(newPassword), TENANT, userId);
        RedisUtils.deleteObject(usedKey);
        RedisUtils.deleteObject(SMS_LIMIT_PREFIX + phone);
        touchLogin(userId);
        return loginEnvelope(userId, false);
    }

    /** API-APP-AUTH-008：修改登录密码（登录态，先校验原密码）。 */
    public Map<String, Object> changePassword(long userId, String oldPassword, String newPassword) {
        if (oldPassword == null || oldPassword.isEmpty()) {
            throw new ServiceException("请输入原密码", 400);
        }
        validatePassword(newPassword, "新密码");
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select login_password_hash from slx_app_user where tenant_id = ? and id = ?", TENANT, userId);
        if (rows.isEmpty()) {
            throw new ServiceException("用户不存在或已注销", 401);
        }
        String stored = AppView.str(rows.get(0).get("login_password_hash"));
        if (stored == null || stored.isBlank()) {
            throw new ServiceException("尚未设置登录密码，请先通过找回密码流程设置", 40033);
        }
        if (!AppPasswordHasher.matches(oldPassword, stored)) {
            throw new ServiceException("原密码不正确", 40030);
        }
        if (oldPassword.equals(newPassword)) {
            throw new ServiceException("新密码不能与原密码相同", 400);
        }
        jdbc.update("update slx_app_user set login_password_hash = ?, update_time = now(3) where tenant_id = ? and id = ?",
            AppPasswordHasher.hash(newPassword), TENANT, userId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("message", "登录密码修改成功");
        return out;
    }

    /** 协议同意留痕（登录与 LEGAL-003 共用）：按 agreement_version_id 幂等 upsert。 */
    public void recordConsents(long userId, List<String> agreementVersionIds, String clientIp, String userAgent) {
        if (agreementVersionIds == null || agreementVersionIds.isEmpty()) {
            throw new ServiceException("请先阅读并同意用户协议与隐私政策", 40023);
        }
        upsertConsents(userId, requireAgreements(agreementVersionIds), clientIp, userAgent);
    }

    /** API-APP-AUTH-006：刷新访问令牌（refresh 轮换，旧 refresh 立即失效）。 */
    public Map<String, Object> refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new ServiceException("refreshToken 不能为空", 400);
        }
        String key = REFRESH_PREFIX + refreshToken;
        String userId = RedisUtils.getCacheObject(key);
        if (userId == null) {
            throw new ServiceException("refreshToken 无效或已过期", 401);
        }
        RedisUtils.deleteObject(key);
        return issueTokens(Long.parseLong(userId));
    }

    /** API-APP-AUTH-007：退出登录（吊销当前 access token）。 */
    public Map<String, Object> logout(String accessToken) {
        AppAuth.logout(accessToken);
        return Map.of("success", true);
    }

    /** API-APP-CONFIG-001：启动引导（游客可调；登录后附带 user/unread）。 */
    public Map<String, Object> bootstrap(Long userId) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("serverTime", AppView.iso(LocalDateTime.now()));
        out.put("loggedIn", userId != null);
        if (userId != null) {
            out.put("user", loadUserSummary(userId));
            out.put("unread", messageService.unreadSummary(userId));
        } else {
            out.put("user", null);
            out.put("unread", null);
        }
        out.put("featureSwitches", loadFeatureSwitches());
        out.put("agreements", loadPublishedAgreements());
        out.put("minSupportedVersion", null);
        out.put("hasPendingDeletion", userId != null && hasPendingDeletion(userId));
        return out;
    }

    /** 当前登录用户的完整摘要（UserSummary）。 */
    public Map<String, Object> loadUserSummary(long userId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_app_user where tenant_id = ? and id = ? limit 1", TENANT, userId);
        if (rows.isEmpty()) {
            throw new ServiceException("用户不存在或已注销", 401);
        }
        Map<String, Object> row = rows.get(0);
        String identity = AppView.upper(row.get("identity"));
        String certStatus = AppView.upper(row.get("cert_status"));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("userId", String.valueOf(userId));
        out.put("nickname", AppView.str(row.get("nickname")));
        out.put("avatarUrl", fileUrlResolver.url(row.get("avatar_file_id"), false));
        out.put("identity", identity);
        out.put("studentCertStatus", certStatus == null || certStatus.isBlank() ? "NONE" : certStatus);
        out.put("teacherCertStatus", teacherCertStatus(userId));
        Integer followers = jdbc.queryForObject(
            "select count(*) from slx_app_follow where tenant_id = ? and target_type = 'USER' and target_id = ?",
            Integer.class, TENANT, userId);
        Integer following = jdbc.queryForObject(
            "select count(*) from slx_app_follow where tenant_id = ? and follower_id = ?",
            Integer.class, TENANT, userId);
        out.put("followerCount", followers == null ? 0 : followers);
        out.put("followingCount", following == null ? 0 : following);
        out.put("pointsBalance", AppView.intVal(row.get("points_balance")) == null ? 0 : AppView.intVal(row.get("points_balance")));
        out.put("bio", row.get("signature"));
        out.put("phoneMasked", row.get("phone_mask"));
        out.put("emailMasked", maskEmail(AppView.str(row.get("email"))));
        return out;
    }

    /** 邮箱掩码：保留首字符与域名（如 zhangsan@a.com → z***@a.com）。 */
    public static String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        int at = email.indexOf('@');
        if (at <= 0) {
            return "***";
        }
        return email.charAt(0) + "***" + email.substring(at);
    }

    public String teacherCertStatus(long userId) {
        List<String> rows = jdbc.queryForList(
            "select status from slx_teacher_certification where tenant_id = ? and user_id = ? order by id desc limit 1",
            String.class, TENANT, userId);
        if (rows.isEmpty() || rows.get(0) == null) {
            return "NONE";
        }
        return AppView.upper(rows.get(0));
    }

    /** 功能开关（slx_feature_switch），bootstrap 与「我的首页聚合」共用。 */
    public Map<String, Boolean> loadFeatureSwitches() {
        Map<String, Boolean> out = new LinkedHashMap<>();
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select switch_key, enabled from slx_feature_switch where tenant_id = ? order by id", TENANT);
        for (Map<String, Object> row : rows) {
            Object enabled = row.get("enabled");
            boolean on = enabled instanceof Boolean b ? b : (AppView.intVal(enabled) != null && AppView.intVal(enabled) == 1);
            out.put(AppView.str(row.get("switch_key")), on);
        }
        return out;
    }

    /** 当前生效（published）协议列表（AgreementSummary），bootstrap / LEGAL-001 / ABOUT-001 共用。 */
    public List<Map<String, Object>> loadPublishedAgreements() {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select id, type, version, effective_at from slx_agreement where tenant_id = ? and status = 'published' order by id",
            TENANT);
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            out.add(agreementSummary(row));
        }
        return out;
    }

    /** 协议摘要（含类型与标题）。 */
    public Map<String, Object> agreementSummary(Map<String, Object> row) {
        String rawType = AppView.str(row.get("type"));
        String type = agreementType(rawType);
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("agreementCode", String.valueOf(row.get("id")));
        item.put("type", type);
        item.put("version", AppView.str(row.get("version")));
        item.put("title", agreementTitle(rawType));
        item.put("effectiveAt", AppView.iso(row.get("effective_at")));
        return item;
    }

    public static String agreementType(String rawType) {
        if ("user_agreement".equalsIgnoreCase(rawType)) {
            return "USER_AGREEMENT";
        }
        if ("privacy_policy".equalsIgnoreCase(rawType)) {
            return "PRIVACY_POLICY";
        }
        return "OTHER";
    }

    public static String agreementTitle(String rawType) {
        if ("user_agreement".equalsIgnoreCase(rawType)) {
            return "闪留学用户服务协议";
        }
        if ("privacy_policy".equalsIgnoreCase(rawType)) {
            return "闪留学隐私政策";
        }
        return "协议文档";
    }

    /** 登录成功统一返回体（LoginResult）：令牌 + 用户摘要；冷静期注销已在登录时撤销。 */
    private Map<String, Object> loginEnvelope(long userId, boolean isNewUser) {
        Map<String, Object> user = loadUserSummary(userId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("tokens", issueTokens(userId));
        out.put("isNewUser", isNewUser);
        out.put("needsIdentitySelection", user.get("identity") == null);
        out.put("user", user);
        out.put("deletionScheduledAt", null);
        return out;
    }

    /** 按手机号查用户；不存在则建号。返回 {userId, isNewUser(0/1)}；封禁账号抛 40310。 */
    private long[] findOrCreateByPhone(String phone, String channel) {
        String phoneHash = phoneCrypto.hmac(phone);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select id, status from slx_app_user where tenant_id = ? and phone_hash = ? limit 1", TENANT, phoneHash);
        if (rows.isEmpty()) {
            long userId = IdWorker.getId();
            jdbc.update("""
                    insert into slx_app_user (id, tenant_id, phone_cipher, phone_hash, phone_mask, nickname, identity, status,
                        cert_status, points_balance, points_frozen, ai_quota_total, ai_quota_used, payment_password_set,
                        recommend_switch, register_channel, last_login_at, deletion_status, create_time, update_time)
                    values (?, ?, ?, ?, ?, ?, null, 'normal', 'none', 0, 0, 0, 0, 0, 1, ?, now(3), 'none', now(3), now(3))
                    """,
                userId, TENANT, phoneCrypto.encrypt(phone), phoneHash, phoneCrypto.mask(phone),
                "闪友" + phone.substring(phone.length() - 4), channel);
            return new long[]{userId, 1};
        }
        Map<String, Object> row = rows.get(0);
        ensureNotBanned(row);
        long userId = AppView.longVal(row.get("id"));
        touchLogin(userId);
        return new long[]{userId, 0};
    }

    private void touchLogin(long userId) {
        jdbc.update("update slx_app_user set last_login_at = now(3), update_time = now(3) where tenant_id = ? and id = ?",
            TENANT, userId);
        cancelPendingDeletion(userId);
    }

    private void ensureNotBanned(Map<String, Object> row) {
        String status = AppView.str(row.get("status"));
        if ("banned".equalsIgnoreCase(status)) {
            throw new ServiceException("账号已被封禁，请联系客服", 40310);
        }
    }

    /** PRD REQ-APP-067：注销冷静期内再次登录自动撤销注销。 */
    private void cancelPendingDeletion(long userId) {
        jdbc.update("""
                update slx_app_user set deletion_status = 'none', deletion_apply_at = null, deletion_effective_at = null,
                    update_time = now(3)
                where tenant_id = ? and id = ? and deletion_status = 'pending'
                """, TENANT, userId);
    }

    private Map<String, Object> issueTokens(long userId) {
        String accessToken = AppAuth.login(userId, accessTimeoutSeconds);
        String refreshToken = UUID.randomUUID().toString().replace("-", "");
        RedisUtils.setCacheObject(REFRESH_PREFIX + refreshToken, String.valueOf(userId), Duration.ofSeconds(refreshTimeoutSeconds));
        LocalDateTime now = LocalDateTime.now();
        Map<String, Object> tokens = new LinkedHashMap<>();
        tokens.put("accessToken", accessToken);
        tokens.put("refreshToken", refreshToken);
        tokens.put("tokenType", "Bearer");
        tokens.put("accessExpiresAt", AppView.iso(now.plusSeconds(accessTimeoutSeconds)));
        tokens.put("refreshExpiresAt", AppView.iso(now.plusSeconds(refreshTimeoutSeconds)));
        return tokens;
    }

    private List<Map<String, Object>> requireAgreements(List<String> agreementVersionIds) {
        if (agreementVersionIds == null || agreementVersionIds.isEmpty()) {
            throw new ServiceException("请先阅读并同意用户协议与隐私政策", 40023);
        }
        List<String> cleaned = agreementVersionIds.stream().filter(s -> s != null && !s.isBlank()).toList();
        if (cleaned.isEmpty()) {
            throw new ServiceException("请先阅读并同意用户协议与隐私政策", 40023);
        }
        List<Map<String, Object>> agreements = loadAgreementsByIds(cleaned);
        if (agreements.size() != cleaned.stream().distinct().count()) {
            throw new ServiceException("协议版本不存在或已失效", 40024);
        }
        return agreements;
    }

    private void upsertConsents(long userId, List<Map<String, Object>> agreements, String clientIp, String userAgent) {
        for (Map<String, Object> agreement : agreements) {
            long agreementId = AppView.longVal(agreement.get("id"));
            String type = AppView.str(agreement.get("type"));
            String version = AppView.str(agreement.get("version"));
            jdbc.update("""
                    insert into slx_app_consent (id, tenant_id, user_id, agreement_id, agreement_type, agreement_version,
                        agreement_version_id, consent_status, consented_at, client_ip, user_agent, create_time)
                    values (?, ?, ?, ?, ?, ?, ?, 'AGREED', now(3), ?, ?, now(3))
                    on duplicate key update consent_status = 'AGREED', consented_at = now(3), client_ip = values(client_ip),
                        user_agent = values(user_agent), update_time = now(3)
                    """,
                IdWorker.getId(), TENANT, userId, agreementId, type, version, agreementId,
                trim(clientIp, 45), trim(userAgent, 255));
        }
    }

    private List<Map<String, Object>> loadAgreementsByIds(List<String> ids) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (String raw : ids) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            long id;
            try {
                id = Long.parseLong(raw.trim());
            } catch (NumberFormatException e) {
                throw new ServiceException("协议版本不存在或已失效", 40024);
            }
            List<Map<String, Object>> rows = jdbc.queryForList(
                "select id, type, version from slx_agreement where tenant_id = ? and id = ? and status = 'published'",
                TENANT, id);
            if (rows.isEmpty()) {
                throw new ServiceException("协议版本不存在或已失效", 40024);
            }
            if (out.stream().noneMatch(r -> String.valueOf(r.get("id")).equals(String.valueOf(id)))) {
                out.add(rows.get(0));
            }
        }
        return out;
    }

    private boolean hasPendingDeletion(long userId) {
        List<String> rows = jdbc.queryForList(
            "select deletion_status from slx_app_user where tenant_id = ? and id = ?", String.class, TENANT, userId);
        return !rows.isEmpty() && "pending".equalsIgnoreCase(rows.get(0));
    }

    private void validatePhone(String phone) {
        if (phone == null || !PHONE_PATTERN.matcher(phone.trim()).matches()) {
            throw new ServiceException("手机号格式不正确", 400);
        }
    }

    private static void validatePassword(String password, String label) {
        if (password == null || password.length() < 6 || password.length() > 16) {
            throw new ServiceException(label + "长度需为 6-16 位", 400);
        }
    }

    private static String trim(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() > max ? value.substring(0, max) : value;
    }
}