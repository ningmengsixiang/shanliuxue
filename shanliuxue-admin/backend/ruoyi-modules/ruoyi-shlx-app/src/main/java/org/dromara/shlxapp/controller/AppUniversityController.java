package org.dromara.shlxapp.controller;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.service.AppContentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 院校库接口（API-APP-UNIV-001/002）。
 */
@RestController
@RequestMapping("/app/universities")
@RequiredArgsConstructor
public class AppUniversityController {

    private final AppContentService contentService;

    /** API-APP-UNIV-001 院校库列表（搜索/筛选，只返回已发布）。 */
    @GetMapping
    public R<Map<String, Object>> list(@RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) String country,
                                       @RequestParam(required = false) String stage,
                                       @RequestParam(required = false) String worldRank,
                                       @RequestParam(required = false) String toefl,
                                       @RequestParam(required = false) String ielts,
                                       @RequestParam(required = false) String annualCostMax,
                                       @RequestParam(required = false) String sort,
                                       @RequestParam(required = false) String cursor,
                                       @RequestParam(required = false) Integer limit) {
        return R.ok(contentService.universities(keyword, country, cursor, limit));
    }

    /** API-APP-UNIV-002 院校详情（三源排名/招生面板/媒体）。 */
    @GetMapping("/{universityId}")
    public R<Map<String, Object>> detail(@PathVariable String universityId) {
        long id;
        try {
            id = Long.parseLong(universityId);
        } catch (NumberFormatException e) {
            return R.fail("院校不存在或已下架");
        }
        return R.ok(contentService.universityDetail(id));
    }
}