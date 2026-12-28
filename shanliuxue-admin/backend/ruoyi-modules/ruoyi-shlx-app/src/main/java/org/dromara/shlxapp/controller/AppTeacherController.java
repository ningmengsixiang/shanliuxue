package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppContentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 名师接口（API-APP-TEACHER-001/002）。
 */
@RestController
@RequestMapping("/app/teachers")
@RequiredArgsConstructor
public class AppTeacherController {

    private final AppContentService contentService;

    /** API-APP-TEACHER-001 名师列表（搜索/筛选）。 */
    @GetMapping
    public R<Map<String, Object>> list(@RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) String stage,
                                       @RequestParam(required = false) String country,
                                       @RequestParam(required = false) String business,
                                       @RequestParam(required = false) String cursor,
                                       @RequestParam(required = false) Integer limit) {
        return R.ok(contentService.teachers(keyword, stage, country, business, cursor, limit));
    }

    /** API-APP-TEACHER-002 名师主页（信息/关注/offer 墙/动态）。 */
    @GetMapping("/{teacherId}")
    public R<Map<String, Object>> detail(@PathVariable String teacherId, HttpServletRequest request) {
        long id;
        try {
            id = Long.parseLong(teacherId);
        } catch (NumberFormatException e) {
            return R.fail("名师不存在");
        }
        return R.ok(contentService.teacherDetail(id, AppAuth.userIdOrNull(request)));
    }
}