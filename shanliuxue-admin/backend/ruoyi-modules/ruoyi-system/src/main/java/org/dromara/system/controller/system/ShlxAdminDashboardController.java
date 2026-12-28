package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.system.service.ShlxAdminUserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** 闪留学管理端看板接口（API-DASHBOARD-TODOS/OVERVIEW/FUNNEL）。 */
@RestController
@RequestMapping("/shlx/dashboard")
@RequiredArgsConstructor
public class ShlxAdminDashboardController {

    private final ShlxAdminUserService service;

    @SaCheckPermission("dashboard:view")
    @GetMapping("/todos")
    public R<Map<String, Object>> todos() {
        return R.ok(service.todos());
    }

    @SaCheckPermission("dashboard:view")
    @GetMapping("/overview")
    public R<Map<String, Object>> overview() {
        return R.ok(service.overview());
    }

    @SaCheckPermission("dashboard:view")
    @GetMapping("/funnel")
    public R<Map<String, Object>> funnel(@RequestParam(required = false) String dateFrom,
                                         @RequestParam(required = false) String dateTo,
                                         @RequestParam(required = false) String identity) {
        return R.ok(service.funnel(dateFrom, dateTo, identity));
    }
}
