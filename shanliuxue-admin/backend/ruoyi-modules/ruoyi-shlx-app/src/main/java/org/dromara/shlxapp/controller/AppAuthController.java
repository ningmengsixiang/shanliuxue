package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.auth.AppAuthService;
import org.dromara.shlxapp.support.AppView;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * App 认证接口（API-APP-AUTH-001/002/006/007）。
 */
@RestController
@RequestMapping("/app/auth")
@RequiredArgsConstructor
public class AppAuthController {

    private final AppAuthService authService;

    /** API-APP-AUTH-001 发送短信验证码（登录/重置密码）。 */
    @PostMapping("/sms-codes")
    public R<Map<String, Object>> smsCodes(@RequestBody Map<String, Object> body) {
        return R.ok(authService.sendSmsCode(AppView.str(body.get("phone")), AppView.str(body.get("scene"))));
    }

    /** API-APP-AUTH-002 手机号验证码登录（未注册自动创建账号，协议同意留痕）。 */
    @PostMapping("/sms-login")
    public R<Map<String, Object>> smsLogin(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        List<String> agreementVersionIds = AppView.stringList(body.get("agreementVersionIds"));
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank()) {
            ip = request.getRemoteAddr();
        }
        Map<String, Object> data = authService.smsLogin(AppView.str(body.get("phone")), AppView.str(body.get("code")),
            agreementVersionIds, ip, request.getHeader("User-Agent"));
        return R.ok(data);
    }

    /** API-APP-AUTH-003 账号（手机号）密码登录。 */
    @PostMapping("/password-login")
    public R<Map<String, Object>> passwordLogin(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return R.ok(authService.passwordLogin(AppView.str(body.get("account")), AppView.str(body.get("password")),
            AppView.stringList(body.get("agreementVersionIds")), clientIp(request), request.getHeader("User-Agent")));
    }

    /** API-APP-AUTH-004 一键登录（开发模拟适配器）。 */
    @PostMapping("/one-click-login")
    public R<Map<String, Object>> oneClickLogin(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return R.ok(authService.oneClickLogin(AppView.str(body.get("carrierToken")),
            AppView.stringList(body.get("agreementVersionIds")), clientIp(request), request.getHeader("User-Agent")));
    }

    /** API-APP-AUTH-005 忘记密码（短信校验后重置并登录）。 */
    @PostMapping("/password-reset")
    public R<Map<String, Object>> passwordReset(@RequestBody Map<String, Object> body) {
        return R.ok(authService.passwordReset(AppView.str(body.get("phone")), AppView.str(body.get("code")),
            AppView.str(body.get("newPassword")), AppView.str(body.get("confirmPassword"))));
    }

    /** API-APP-AUTH-006 刷新访问令牌（refresh 轮换）。 */
    @PostMapping("/token/refresh")
    public R<Map<String, Object>> refresh(@RequestBody Map<String, Object> body) {
        return R.ok(authService.refresh(AppView.str(body.get("refreshToken"))));
    }

    private static String clientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        return (ip == null || ip.isBlank()) ? request.getRemoteAddr() : ip;
    }

    /** API-APP-AUTH-007 退出登录（吊销当前 access token）。 */
    @PostMapping("/logout")
    public R<Map<String, Object>> logout(HttpServletRequest request) {
        AppAuth.requireUserId(request);
        return R.ok(authService.logout(AppAuth.bearerToken(request)));
    }
}