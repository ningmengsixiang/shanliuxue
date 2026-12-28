package org.dromara.shlxapp.controller;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.service.AppLibraryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 招生项目接口（API-APP-PROGRAM-001 / 002 / 003）。
 */
@RestController
@RequestMapping("/app/enrollment-projects")
@RequiredArgsConstructor
public class AppProgramController {

    private final AppLibraryService libraryService;

    /** API-APP-PROGRAM-001 招生项目列表（筛选；游客可用）。 */
    @GetMapping
    public R<Map<String, Object>> list(@RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) String stage,
                                       @RequestParam(required = false) String country,
                                       @RequestParam(required = false) String universityRank,
                                       @RequestParam(required = false) String cursor,
                                       @RequestParam(required = false) Integer limit) {
        return R.ok(libraryService.enrollmentProjects(keyword, stage, country, universityRank, cursor, limit));
    }

    /** API-APP-PROGRAM-002 招生项目详情（游客可用）。 */
    @GetMapping("/{projectId}")
    public R<Map<String, Object>> detail(@PathVariable String projectId) {
        return R.ok(libraryService.enrollmentProjectDetail(projectId));
    }

    /** API-APP-PROGRAM-003 按机构分配的客服二维码（游客可用）。 */
    @GetMapping("/{projectId}/service-qr")
    public R<Map<String, Object>> serviceQr(@PathVariable String projectId) {
        return R.ok(libraryService.enrollmentProjectServiceQr(projectId));
    }
}