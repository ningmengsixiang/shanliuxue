package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppRateTestService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 录取率测试接口（API-APP-RATE-002/003/004）。
 */
@RestController
@RequestMapping("/app/rate-tests")
@RequiredArgsConstructor
public class AppRateTestController {

    private final AppRateTestService rateTestService;

    /** API-APP-RATE-001 录取率测试入口（参与人数/滚动播报/大家都在测）。 */
    @GetMapping("/entry")
    public R<Map<String, Object>> entry() {
        return R.ok(rateTestService.entry());
    }

    /** API-APP-RATE-002 动态表单配置（四字段/满分/选项）。 */
    @GetMapping("/form-config")
    public R<Map<String, Object>> formConfig(@RequestParam(required = false) String universityId,
                                             @RequestParam(required = false) String applicationStage) {
        return R.ok(rateTestService.formConfig());
    }

    /** API-APP-RATE-003 提交录取率测试并生成报告（登录后）。 */
    @PostMapping
    public R<Map<String, Object>> submit(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(rateTestService.submit(userId, body));
    }

    /** API-APP-RATE-004 报告详情（仅本人）。 */
    @GetMapping("/records/{recordId}")
    public R<Map<String, Object>> record(@PathVariable String recordId, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        long id;
        try {
            id = Long.parseLong(recordId);
        } catch (NumberFormatException e) {
            return R.fail("测试报告不存在");
        }
        return R.ok(rateTestService.record(userId, id));
    }

    /** API-APP-RATE-005 脱敏分享内容（无姓名与成绩明细）。 */
    @GetMapping("/records/{recordId}/share")
    public R<Map<String, Object>> share(@PathVariable String recordId, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        long id;
        try {
            id = Long.parseLong(recordId);
        } catch (NumberFormatException e) {
            return R.fail("测试报告不存在");
        }
        return R.ok(rateTestService.share(userId, id));
    }
}