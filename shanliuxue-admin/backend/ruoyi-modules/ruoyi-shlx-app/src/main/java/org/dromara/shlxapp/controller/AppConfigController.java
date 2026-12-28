package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppLegalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 公共配置接口：API-APP-ABOUT-001（关于我们）、API-APP-INVITE-001（邀请好友配置）。
 */
@RestController
@RequiredArgsConstructor
public class AppConfigController {

    private final AppLegalService legalService;

    /** API-APP-ABOUT-001 关于我们（游客可调）。 */
    @GetMapping("/app/about")
    public R<Map<String, Object>> about() {
        return R.ok(legalService.about());
    }

    /** API-APP-INVITE-001 邀请好友活动配置（登录态；未配置返回 enabled=false）。 */
    @GetMapping("/app/invitations/config")
    public R<Map<String, Object>> invitationConfig(HttpServletRequest request) {
        AppAuth.requireUserId(request);
        return R.ok(legalService.invitationConfig());
    }
}