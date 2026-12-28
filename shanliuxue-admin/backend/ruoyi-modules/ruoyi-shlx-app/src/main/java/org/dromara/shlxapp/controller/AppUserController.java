package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppProfileService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 用户主页接口：API-APP-ME-010（游客与登录态均可访问）。
 */
@RestController
@RequiredArgsConstructor
public class AppUserController {

    private final AppProfileService profileService;

    /** API-APP-ME-010 他人主页（公开资料、关注关系、档案摘要、已发布动态）。 */
    @GetMapping("/app/users/{userId}")
    public R<Map<String, Object>> publicProfile(@PathVariable("userId") String userId, HttpServletRequest request) {
        Long viewerId = AppAuth.userIdOrNull(request);
        return R.ok(profileService.publicProfile(userId, viewerId));
    }
}