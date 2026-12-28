package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.auth.AppAuthService;
import org.dromara.shlxapp.service.AppMeService;
import org.dromara.shlxapp.service.AppPointsService;
import org.dromara.shlxapp.support.AppView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App「我的」接口：资料编辑 / 身份选择 / 我的首页聚合 / 账号与隐私设置 / 登录密码修改 / 注销申请 /
 * 支付密码 / 积分签到任务（API-APP-ME-001..006、ME-012、ME-013、AUTH-008、POINTS-001..004）。
 */
@RestController
@RequestMapping("/app/me")
@RequiredArgsConstructor
public class AppMeController {

    private final AppMeService meService;
    private final AppAuthService authService;
    private final AppPointsService pointsService;

    /** API-APP-ME-002 编辑个人资料。 */
    @PatchMapping
    public R<Map<String, Object>> updateProfile(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(meService.updateProfile(userId, body));
    }

    /** API-APP-ME-003 首次选择或切换身份。 */
    @PutMapping("/identity")
    public R<Map<String, Object>> changeIdentity(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(meService.changeIdentity(userId, body));
    }

    /** API-APP-ME-001 我的首页聚合。 */
    @GetMapping("/summary")
    public R<Map<String, Object>> summary(HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(meService.summary(userId));
    }

    /** API-APP-ME-004 账号/隐私/支付设置。 */
    @GetMapping("/settings")
    public R<Map<String, Object>> settings(HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(meService.settings(userId));
    }

    /** API-APP-ME-005 更新隐私设置。 */
    @PatchMapping("/settings")
    public R<Map<String, Object>> updateSettings(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(meService.updateSettings(userId, body));
    }

    /** API-APP-AUTH-008 修改登录密码。 */
    @PutMapping("/password")
    public R<Map<String, Object>> changePassword(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(authService.changePassword(userId, AppView.str(body.get("oldPassword")), AppView.str(body.get("newPassword"))));
    }

    /** API-APP-ME-006 账号注销申请（二次确认 + 7 天冷静期）。 */
    @PostMapping("/deletion")
    public R<Map<String, Object>> applyDeletion(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(meService.applyDeletion(userId, body));
    }

    /** API-APP-ME-012 设置/修改支付密码。 */
    @PutMapping("/payment-password")
    public R<Map<String, Object>> setPaymentPassword(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(meService.setPaymentPassword(userId, body));
    }

    /** API-APP-ME-013 支付密码找回（短信验证）。 */
    @PostMapping("/payment-password/reset")
    public R<Map<String, Object>> resetPaymentPassword(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(meService.resetPaymentPassword(userId, body));
    }

    /** API-APP-POINTS-001 我的积分与任务。 */
    @GetMapping("/points")
    public R<Map<String, Object>> points(HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(pointsService.summary(userId));
    }

    /** API-APP-POINTS-002 每日签到。 */
    @PostMapping("/checkins")
    public R<Map<String, Object>> checkin(HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(pointsService.checkin(userId));
    }

    /** API-APP-POINTS-003 领取每日任务奖励。 */
    @PostMapping("/tasks/{taskId}/claim")
    public R<Map<String, Object>> claimTask(@PathVariable("taskId") String taskId, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(pointsService.claimTask(userId, taskId));
    }

    /** API-APP-POINTS-004 积分流水。 */
    @GetMapping("/points/ledger")
    public R<Map<String, Object>> ledger(@RequestParam(value = "type", required = false) String type,
                                         @RequestParam(value = "cursor", required = false) String cursor,
                                         @RequestParam(value = "limit", required = false) Integer limit,
                                         HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(pointsService.ledger(userId, type, cursor, limit));
    }
}