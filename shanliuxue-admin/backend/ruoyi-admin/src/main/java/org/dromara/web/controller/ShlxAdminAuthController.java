package org.dromara.web.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.stp.parameter.SaLoginParameter;
import cn.hutool.core.util.IdUtil;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.domain.model.LoginUser;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.encrypt.annotation.ApiEncrypt;
import org.dromara.common.redis.utils.RedisUtils;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.core.utils.ServletUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 闪留学管理端认证接口（API-001-FIELDS-001 §3.1–3.6 / §3.10）：
 * API-AUTH-CODE / LOGIN / REFRESH / LOGOUT / ME / OTP-SEND / OTP-VERIFY。
 * 登录与验证码复用既有 RuoYi 实现（加密请求体、验证码、Sa-Token）。
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/shlx/auth")
public class ShlxAdminAuthController {

    private static final String OTP_KEY = "shlx:admin:otp:";
    private static final String SENSITIVE_KEY = "shlx:admin:sensitive:";

    private final AuthController authController;
    private final CaptchaController captchaController;
    private final JdbcTemplate jdbc;

    /** API-AUTH-CODE：登录图形验证码（公开）。 */
    @SaIgnore
    @GetMapping("/code")
    public R<?> code() {
        return captchaController.getCode();
    }

    /** API-AUTH-LOGIN：账号密码登录（与 /auth/login 同口径，加密请求体，返回 snake_case 令牌字段）。 */
    @SaIgnore
    @ApiEncrypt
    @PostMapping("/login")
    public R<?> login(@RequestBody String body) {
        return authController.login(body);
    }

    /** API-AUTH-REFRESH：使用 refresh_token 换取新令牌（轮换）。 */
    @SaIgnore
    @PostMapping("/refresh")
    public R<Map<String, Object>> refresh(@RequestBody(required = false) Map<String, Object> body) {
        String refresh = body == null || body.get("refreshToken") == null ? "" : String.valueOf(body.get("refreshToken")).trim();
        if (refresh.isEmpty()) {
            throw new ServiceException("refreshToken 不能为空", 400);
        }
        Object loginId = StpUtil.getLoginIdByToken(refresh);
        if (loginId == null) {
            throw new ServiceException("refreshToken 无效或已过期", 401);
        }
        SaSession session = StpUtil.getTokenSessionByToken(refresh);
        LoginUser loginUser = session == null ? null : (LoginUser) session.get(LoginHelper.LOGIN_USER_KEY);
        if (loginUser == null) {
            throw new ServiceException("登录会话已失效，请重新登录", 401);
        }
        String clientId = ServletUtils.getRequest() == null ? null : ServletUtils.getRequest().getHeader(LoginHelper.CLIENT_KEY);
        StpUtil.logoutByTokenValue(refresh);
        SaLoginParameter parameter = new SaLoginParameter();
        if (clientId != null && !clientId.isBlank()) {
            parameter.setExtra(LoginHelper.CLIENT_KEY, clientId);
        }
        LoginHelper.login(loginUser, parameter);
        return R.ok(tokenMap(StpUtil.getTokenValue(), StpUtil.getTokenTimeout(), null));
    }

    /** API-AUTH-LOGOUT：退出登录，当前会话失效。 */
    @PostMapping("/logout")
    public R<Void> logout() {
        StpUtil.logout();
        return R.ok();
    }

    /** API-AUTH-ME：当前账号、角色与权限码。 */
    @GetMapping("/me")
    public R<Map<String, Object>> me() {
        long userId = LoginHelper.getUserId();
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select user_id, user_name, nick_name, email, phone_mask, status, mfa_enabled from sys_user where user_id = ? and del_flag = '0'", userId);
        if (rows.isEmpty()) {
            throw new ServiceException("账号不存在", 401);
        }
        Map<String, Object> u = rows.get(0);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("userId", String.valueOf(u.get("user_id")));
        out.put("username", str(u.get("user_name")));
        out.put("realName", str(u.get("nick_name")));
        String phoneMask = str(u.get("phone_mask"));
        out.put("phoneMasked", phoneMask == null || phoneMask.isBlank() ? null : phoneMask);
        out.put("email", str(u.get("email")));
        out.put("status", str(u.get("status")));
        out.put("mfaEnabled", u.get("mfa_enabled") != null && (u.get("mfa_enabled") instanceof Boolean b ? b : "1".equals(String.valueOf(u.get("mfa_enabled")))));
        List<Map<String, Object>> roles = new ArrayList<>();
        List<String> perms = new ArrayList<>();
        List<Map<String, Object>> rrows = jdbc.queryForList(
            "select r.role_id, r.role_key, r.role_name from sys_role r join sys_user_role ur on ur.role_id = r.role_id where ur.user_id = ? and r.del_flag = '0'", userId);
        List<Long> roleIds = new ArrayList<>();
        for (Map<String, Object> r : rrows) {
            Map<String, Object> it = new LinkedHashMap<>();
            it.put("roleId", String.valueOf(r.get("role_id")));
            it.put("roleCode", str(r.get("role_key")));
            it.put("roleName", str(r.get("role_name")));
            roles.add(it);
            roleIds.add(((Number) r.get("role_id")).longValue());
        }
        if (!roleIds.isEmpty()) {
            String in = String.join(",", roleIds.stream().map(String::valueOf).toList());
            List<Map<String, Object>> prows = jdbc.queryForList(
                "select distinct m.perms from sys_menu m join sys_role_menu rm on rm.menu_id = m.menu_id where rm.role_id in (" + in + ") and m.perms is not null and m.perms <> '' and m.status = '0'");
            for (Map<String, Object> p : prows) {
                String code = str(p.get("perms"));
                if (code != null && !code.isBlank() && !perms.contains(code)) {
                    perms.add(code);
                }
            }
        }
        // 超级管理员角色直接授予全部权限码
        if (roles.stream().anyMatch(x -> "superadmin".equals(x.get("roleCode")))) {
            List<Map<String, Object>> all = jdbc.queryForList("select distinct perms from sys_menu where perms is not null and perms <> '' and status = '0'");
            for (Map<String, Object> p : all) {
                String code = str(p.get("perms"));
                if (code != null && !code.isBlank() && !perms.contains(code)) {
                    perms.add(code);
                }
            }
        }
        out.put("roles", roles);
        out.put("permissionCodes", perms);
        return R.ok(out);
    }

    /** API-AUTH-OTP-SEND：发送敏感操作验证码（开发期固定码 123456，写入 Redis 5 分钟）。 */
    @PostMapping("/otp/send")
    public R<Map<String, Object>> otpSend(@RequestBody(required = false) Map<String, Object> body) {
        long userId = LoginHelper.getUserId();
        String scene = body == null || body.get("scene") == null ? "" : String.valueOf(body.get("scene")).trim();
        if (scene.isEmpty() || scene.length() > 64) {
            throw new ServiceException("scene 必填且不超过 64 字符", 400);
        }
        String channel = body.get("channel") == null ? null : String.valueOf(body.get("channel")).trim().toLowerCase();
        List<Map<String, Object>> rows = jdbc.queryForList("select phone_mask, email from sys_user where user_id = ?", userId);
        String masked = null;
        if (!rows.isEmpty()) {
            if ("email".equals(channel)) {
                String email = str(rows.get(0).get("email"));
                if (email != null && email.contains("@")) {
                    masked = email.substring(0, 1) + "***" + email.substring(email.indexOf('@'));
                }
            } else {
                masked = str(rows.get(0).get("phone_mask"));
            }
        }
        String key = OTP_KEY + userId + ":" + scene;
        RedisUtils.setCacheObject(key, "123456", Duration.ofMinutes(5));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("sent", true);
        out.put("maskedReceiver", masked == null || masked.isBlank() ? "管理员绑定手机号" : masked);
        out.put("expiresInSeconds", 300);
        return R.ok(out);
    }

    /** API-AUTH-OTP-VERIFY：校验验证码并返回 sensitive_token（15 分钟，绑定 userId+scene）。 */
    @PostMapping("/otp/verify")
    public R<Map<String, Object>> otpVerify(@RequestBody(required = false) Map<String, Object> body) {
        long userId = LoginHelper.getUserId();
        String scene = body == null || body.get("scene") == null ? "" : String.valueOf(body.get("scene")).trim();
        String code = body == null || body.get("code") == null ? "" : String.valueOf(body.get("code")).trim();
        if (scene.isEmpty()) {
            throw new ServiceException("scene 不能为空", 400);
        }
        if (code.isEmpty()) {
            throw new ServiceException("验证码不能为空", 400);
        }
        String key = OTP_KEY + userId + ":" + scene;
        Object cached = RedisUtils.getCacheObject(key);
        if (cached == null) {
            throw new ServiceException("验证码已过期，请重新发送", 400);
        }
        if (!code.equals(String.valueOf(cached))) {
            throw new ServiceException("验证码错误", 400);
        }
        RedisUtils.deleteObject(key);
        String token = IdUtil.fastSimpleUUID();
        RedisUtils.setCacheObject(SENSITIVE_KEY + token, userId + ":" + scene, Duration.ofMinutes(15));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("sensitiveToken", token);
        out.put("expiresInSeconds", 900);
        out.put("scene", scene);
        return R.ok(out);
    }

    private static Map<String, Object> tokenMap(String access, long expireIn, String refresh) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("access_token", access);
        out.put("refresh_token", refresh);
        out.put("expire_in", expireIn);
        out.put("refresh_expire_in", null);
        out.put("client_id", "e5cd7e4891bf95d1d19206ce24a7b32e");
        out.put("scope", null);
        out.put("openid", null);
        return out;
    }

    private static String str(Object v) {
        return v == null ? null : String.valueOf(v);
    }
}
