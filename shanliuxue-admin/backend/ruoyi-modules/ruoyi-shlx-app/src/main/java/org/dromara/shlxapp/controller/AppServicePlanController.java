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
 * App 服务方案接口（API-APP-PLAN-001 / 002）。
 */
@RestController
@RequestMapping("/app/service-plans")
@RequiredArgsConstructor
public class AppServicePlanController {

    private final AppLibraryService libraryService;

    /** API-APP-PLAN-001 服务方案列表（按国家/申请阶段；游客可用）。 */
    @GetMapping
    public R<Map<String, Object>> list(@RequestParam(required = false) String country,
                                       @RequestParam(required = false) String stage,
                                       @RequestParam(required = false) String cursor,
                                       @RequestParam(required = false) Integer limit) {
        return R.ok(libraryService.servicePlans(country, stage, cursor, limit));
    }

    /** API-APP-PLAN-002 服务方案详情（游客可用）。 */
    @GetMapping("/{planId}")
    public R<Map<String, Object>> detail(@PathVariable String planId) {
        return R.ok(libraryService.servicePlanDetail(planId));
    }
}