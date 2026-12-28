package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppInteractionService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 我的收藏接口（API-APP-ME-007 / 008 / 009）。
 */
@RestController
@RequestMapping("/app/me/collections")
@RequiredArgsConstructor
public class AppCollectionController {

    private final AppInteractionService interactionService;

    /** API-APP-ME-007 我的收藏（六类）。 */
    @GetMapping
    public R<Map<String, Object>> list(@RequestParam(required = false) String kind,
                                       @RequestParam(required = false) String cursor,
                                       @RequestParam(required = false) Integer limit,
                                       HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(interactionService.collections(userId, kind, cursor, limit));
    }

    /** API-APP-ME-008 收藏对象。 */
    @PutMapping("/{kind}/{targetId}")
    public R<Map<String, Object>> collect(@PathVariable String kind,
                                          @PathVariable String targetId,
                                          HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(interactionService.collect(userId, kind, targetId));
    }

    /** API-APP-ME-009 取消收藏。 */
    @DeleteMapping("/{kind}/{targetId}")
    public R<Map<String, Object>> uncollect(@PathVariable String kind,
                                            @PathVariable String targetId,
                                            HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(interactionService.uncollect(userId, kind, targetId));
    }
}