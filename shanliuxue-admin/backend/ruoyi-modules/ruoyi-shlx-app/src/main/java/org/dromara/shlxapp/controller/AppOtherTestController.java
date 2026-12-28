package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppOtherTestService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 其他测试接口（API-APP-OTHER-001..004：学历提升评估 / 移民评估）。
 */
@RestController
@RequiredArgsConstructor
public class AppOtherTestController {

    private final AppOtherTestService otherTestService;

    /** API-APP-OTHER-001 其他测试列表。 */
    @GetMapping("/app/other-tests")
    public R<Map<String, Object>> list(HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(otherTestService.list(userId));
    }

    /** API-APP-OTHER-002 其他测试题目。 */
    @GetMapping("/app/other-tests/{testId}/questions")
    public R<Map<String, Object>> questions(@PathVariable String testId, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(otherTestService.questions(userId, testId));
    }

    /** API-APP-OTHER-003 提交其他测试答案并出结果。 */
    @PostMapping("/app/other-tests/{testId}/submissions")
    public R<Map<String, Object>> submit(@PathVariable String testId,
                                         @RequestBody Map<String, Object> body,
                                         HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(otherTestService.submit(userId, testId, body));
    }

    /** API-APP-OTHER-004 查看历史测试结果。 */
    @GetMapping("/app/other-tests/records/{recordId}")
    public R<Map<String, Object>> record(@PathVariable String recordId, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(otherTestService.record(userId, recordId));
    }
}