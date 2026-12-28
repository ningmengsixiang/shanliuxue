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
 * App 科研讲座接口（API-APP-LECTURE-001 / 002 / 003）。
 */
@RestController
@RequestMapping("/app/lectures")
@RequiredArgsConstructor
public class AppLectureController {

    private final AppLibraryService libraryService;

    /** API-APP-LECTURE-001 科研讲座列表（游客可用）。 */
    @GetMapping
    public R<Map<String, Object>> list(@RequestParam(required = false) String cursor,
                                       @RequestParam(required = false) Integer limit) {
        return R.ok(libraryService.lectures(cursor, limit));
    }

    /** API-APP-LECTURE-002 科研讲座详情与播放信息（游客可读；已登录返回本人进度）。 */
    @GetMapping("/{lectureId}")
    public R<Map<String, Object>> detail(@PathVariable String lectureId, HttpServletRequest request) {
        return R.ok(libraryService.lectureDetail(lectureId, AppAuth.userIdOrNull(request)));
    }

    /** API-APP-LECTURE-003 保存观播进度（按用户+讲座）。 */
    @PutMapping("/{lectureId}/progress")
    public R<Map<String, Object>> saveProgress(@PathVariable String lectureId,
                                               @RequestBody(required = false) Map<String, Object> body,
                                               HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(libraryService.saveLectureProgress(userId, lectureId, body));
    }
}