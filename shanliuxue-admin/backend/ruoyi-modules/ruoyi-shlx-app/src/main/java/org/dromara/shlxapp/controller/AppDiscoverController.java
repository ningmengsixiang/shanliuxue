package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppDiscoverService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 发现接口：首页（API-APP-HOME-001）、综合搜索（API-APP-SEARCH-001）、热门搜索（API-APP-SEARCH-002）。
 */
@RestController
@RequestMapping("/app")
@RequiredArgsConstructor
public class AppDiscoverController {

    private final AppDiscoverService discoverService;

    /** API-APP-HOME-001 学生端首页（按身份配置的区块；游客可用）。 */
    @GetMapping("/home")
    public R<Map<String, Object>> home(@RequestParam(required = false) String identity, HttpServletRequest request) {
        return R.ok(discoverService.home(identity, AppAuth.userIdOrNull(request)));
    }

    /** API-APP-SEARCH-002 热门搜索（综合/圈子/商城）。 */
    @GetMapping("/search/hot")
    public R<Map<String, Object>> hotSearch(@RequestParam(required = false) String scene) {
        return R.ok(discoverService.hotSearch(scene));
    }

    /** API-APP-SEARCH-001 综合搜索/列表内搜索（按 scope）。 */
    @GetMapping("/search")
    public R<Map<String, Object>> search(@RequestParam(required = false) String q,
                                         @RequestParam(required = false) String scope,
                                         @RequestParam(required = false) String cursor,
                                         @RequestParam(required = false) Integer limit,
                                         HttpServletRequest request) {
        return R.ok(discoverService.search(q, scope, cursor, limit, AppAuth.userIdOrNull(request)));
    }
}