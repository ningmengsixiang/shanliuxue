package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppInteractionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 关注接口：我的关注/粉丝（API-APP-ME-011）、关注/取关用户（API-APP-ME-014）、关注/取关名师（API-APP-TEACHER-003）。
 */
@RestController
@RequestMapping("/app")
@RequiredArgsConstructor
public class AppFollowController {

    private final AppInteractionService interactionService;

    /** API-APP-ME-011 我的关注/粉丝列表（type=followers|following）。 */
    @GetMapping("/me/follows")
    public R<Map<String, Object>> follows(@RequestParam(required = false) String type,
                                          @RequestParam(required = false) String cursor,
                                          @RequestParam(required = false) Integer limit,
                                          HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(interactionService.follows(userId, type, cursor, limit));
    }

    /** API-APP-ME-014 关注/取关用户。 */
    @PutMapping("/users/{userId}/follow")
    public R<Map<String, Object>> followUser(@PathVariable String userId,
                                             @RequestBody Map<String, Object> body,
                                             HttpServletRequest request) {
        long me = AppAuth.requireUserId(request);
        return R.ok(interactionService.followUser(me, userId, body));
    }

    /** API-APP-TEACHER-003 关注/取关名师。 */
    @PutMapping("/teachers/{teacherId}/follow")
    public R<Map<String, Object>> followTeacher(@PathVariable String teacherId,
                                                @RequestBody Map<String, Object> body,
                                                HttpServletRequest request) {
        long me = AppAuth.requireUserId(request);
        return R.ok(interactionService.followTeacher(me, teacherId, body));
    }
}