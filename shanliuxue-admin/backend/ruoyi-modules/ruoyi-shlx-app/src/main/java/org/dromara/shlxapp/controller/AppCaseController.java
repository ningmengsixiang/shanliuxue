package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppLibraryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 全球案例接口（API-APP-CASE-001 / 002 / 003）。
 */
@RestController
@RequestMapping("/app/cases")
@RequiredArgsConstructor
public class AppCaseController {

    private final AppLibraryService libraryService;

    /** API-APP-CASE-001 全球案例列表（筛选；游客可用）。 */
    @GetMapping
    public R<Map<String, Object>> list(@RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) String stage,
                                       @RequestParam(required = false) String country,
                                       @RequestParam(required = false) String majorDirection,
                                       @RequestParam(required = false) String cursor,
                                       @RequestParam(required = false) Integer limit) {
        return R.ok(libraryService.cases(keyword, stage, country, majorDirection, cursor, limit));
    }

    /** API-APP-CASE-002 案例详情（游客可读；已登录返回 liked/followed）。 */
    @GetMapping("/{caseId}")
    public R<Map<String, Object>> detail(@PathVariable String caseId, HttpServletRequest request) {
        return R.ok(libraryService.caseDetail(caseId, AppAuth.userIdOrNull(request)));
    }

    /** API-APP-CASE-003 案例点赞/取消点赞。 */
    @PutMapping("/{caseId}/like")
    public R<Map<String, Object>> like(@PathVariable String caseId,
                                       @RequestBody(required = false) Map<String, Object> body,
                                       HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(libraryService.likeCase(userId, caseId, body));
    }
}