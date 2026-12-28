package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppSchoolService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 我的选校接口（API-APP-SCHOOL-001..005；x-access=student）。
 */
@RestController
@RequestMapping("/app/me/school-list")
@RequiredArgsConstructor
public class AppSchoolController {

    private final AppSchoolService schoolService;

    /** API-APP-SCHOOL-001 我的选校列表。 */
    @GetMapping
    public R<Map<String, Object>> list(@RequestParam(required = false) String cursor,
                                       @RequestParam(required = false) Integer limit,
                                       HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(schoolService.list(userId, cursor, limit));
    }

    /** API-APP-SCHOOL-002 添加院校到我的选校（上限 20）。 */
    @PostMapping
    public R<Map<String, Object>> add(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(schoolService.add(userId, body));
    }

    /** API-APP-SCHOOL-005 两所院校对比（固定 2 所）。 */
    @GetMapping("/compare")
    public R<Map<String, Object>> compare(@RequestParam(required = false) String leftItemId,
                                          @RequestParam(required = false) String rightItemId,
                                          HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(schoolService.compare(userId, leftItemId, rightItemId));
    }

    /** API-APP-SCHOOL-003 设置选校标签（冲刺/核心/保底）。 */
    @PatchMapping("/{itemId}")
    public R<Map<String, Object>> updateTier(@PathVariable String itemId,
                                             @RequestBody Map<String, Object> body,
                                             HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(schoolService.updateTier(userId, itemId, body));
    }

    /** API-APP-SCHOOL-004 删除我的选校。 */
    @DeleteMapping("/{itemId}")
    public R<Map<String, Object>> remove(@PathVariable String itemId, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(schoolService.remove(userId, itemId));
    }
}