package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.auth.AppAuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 启动引导接口（API-APP-CONFIG-001）。
 */
@RestController
@RequestMapping("/app")
@RequiredArgsConstructor
public class AppBootstrapController {

    private final AppAuthService authService;

    /** 游客可调；未登录返回 loggedIn=false、user=null、unread=null。 */
    @GetMapping("/bootstrap")
    public R<Map<String, Object>> bootstrap(HttpServletRequest request) {
        return R.ok(authService.bootstrap(AppAuth.userIdOrNull(request)));
    }
}