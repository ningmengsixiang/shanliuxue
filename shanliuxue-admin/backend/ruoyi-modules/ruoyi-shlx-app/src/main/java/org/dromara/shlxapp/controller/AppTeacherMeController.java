package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppTeacherService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 老师端「工作台」接口（API-002 TCH 域 API-APP-TCH-001..007）：
 * 概览、基本资料、资料提交审核、认证中心、实名认证、学历认证。
 */
@RestController
@RequestMapping("/app/teacher")
@RequiredArgsConstructor
public class AppTeacherMeController {

    private final AppTeacherService teacherService;

    /** API-APP-TCH-001 老师端概览。 */
    @GetMapping("/overview")
    public R<Map<String, Object>> overview(HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(teacherService.overview(userId));
    }

    /** API-APP-TCH-002 老师基本资料（本人）。 */
    @GetMapping("/profile")
    public R<Map<String, Object>> profile(HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(teacherService.getProfile(userId));
    }

    /** API-APP-TCH-003 保存老师基本资料（多选上限 8）。 */
    @PutMapping("/profile")
    public R<Map<String, Object>> saveProfile(@RequestBody(required = false) Map<String, Object> body,
                                              HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(teacherService.saveProfile(userId, body == null ? Map.of() : body));
    }

    /** API-APP-TCH-004 提交老师资料审核。 */
    @PostMapping("/profile/submit")
    public R<Map<String, Object>> submitProfile(HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(teacherService.submitProfile(userId));
    }

    /** API-APP-TCH-005 老师认证中心（实名 / 学历状态）。 */
    @GetMapping("/certifications")
    public R<Map<String, Object>> certifications(HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(teacherService.certifications(userId));
    }

    /** API-APP-TCH-006 提交老师实名认证（OCR + 活体）。 */
    @PostMapping("/certifications/real-name")
    public R<Map<String, Object>> submitRealName(@RequestBody(required = false) Map<String, Object> body,
                                                 HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(teacherService.submitRealName(userId, body == null ? Map.of() : body));
    }

    /** API-APP-TCH-007 提交学历认证（证书 / 编号 / 发证时间）。 */
    @PostMapping("/certifications/education")
    public R<Map<String, Object>> submitEducation(@RequestBody(required = false) Map<String, Object> body,
                                                  HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(teacherService.submitEducation(userId, body == null ? Map.of() : body));
    }
}