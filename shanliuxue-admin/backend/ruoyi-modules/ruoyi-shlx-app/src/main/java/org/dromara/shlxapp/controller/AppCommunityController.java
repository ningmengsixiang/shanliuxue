package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppCommunityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 社区接口（API-APP-COMM-001..013）。
 */
@RestController
@RequiredArgsConstructor
public class AppCommunityController {

    private final AppCommunityService communityService;

    /** API-APP-COMM-001 帖子流（圈子发现/关注/城市/话题/院校）。 */
    @GetMapping("/app/community/posts")
    public R<Map<String, Object>> posts(@RequestParam(required = false) String tab,
                                        @RequestParam(required = false) String city,
                                        @RequestParam(required = false) String topicId,
                                        @RequestParam(required = false) String universityId,
                                        @RequestParam(required = false) String cursor,
                                        @RequestParam(required = false) Integer limit,
                                        HttpServletRequest request) {
        return R.ok(communityService.posts(tab, city, topicId, universityId, cursor, limit, AppAuth.userIdOrNull(request)));
    }

    /** API-APP-COMM-002 帖子详情（含评论首屏）。 */
    @GetMapping("/app/community/posts/{postId}")
    public R<Map<String, Object>> postDetail(@PathVariable String postId, HttpServletRequest request) {
        return R.ok(communityService.postDetail(postId, AppAuth.userIdOrNull(request)));
    }

    /** API-APP-COMM-003 发布帖子/院校讨论（先发后审）。 */
    @PostMapping("/app/community/posts")
    public R<Map<String, Object>> createPost(@RequestHeader(value = "Idempotency-Key", required = false) String idemKey,
                                             @RequestBody(required = false) Map<String, Object> body,
                                             HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(communityService.createPost(userId, idemKey, body));
    }

    /** API-APP-COMM-004 编辑帖子/草稿（仅作者）。 */
    @PatchMapping("/app/community/posts/{postId}")
    public R<Map<String, Object>> updatePost(@PathVariable String postId,
                                             @RequestBody(required = false) Map<String, Object> body,
                                             HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(communityService.updatePost(userId, postId, body));
    }

    /** API-APP-COMM-005 帖子评论列表（含楼中楼）。 */
    @GetMapping("/app/community/posts/{postId}/comments")
    public R<Map<String, Object>> comments(@PathVariable String postId,
                                           @RequestParam(required = false) String cursor,
                                           @RequestParam(required = false) Integer limit,
                                           HttpServletRequest request) {
        return R.ok(communityService.comments(postId, cursor, limit, AppAuth.userIdOrNull(request)));
    }

    /** API-APP-COMM-006 发表评论/回复。 */
    @PostMapping("/app/community/posts/{postId}/comments")
    public R<Map<String, Object>> createComment(@PathVariable String postId,
                                                @RequestBody(required = false) Map<String, Object> body,
                                                HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(communityService.createComment(userId, postId, body));
    }

    /** API-APP-COMM-007 点赞/收藏帖子。 */
    @PutMapping("/app/community/posts/{postId}/reaction")
    public R<Map<String, Object>> react(@PathVariable String postId,
                                        @RequestBody(required = false) Map<String, Object> body,
                                        HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(communityService.react(userId, postId, body));
    }

    /** API-APP-COMM-008 城市定位页。 */
    @GetMapping("/app/community/cities")
    public R<Map<String, Object>> cities() {
        return R.ok(communityService.cities());
    }

    /** API-APP-COMM-009 话题页。 */
    @GetMapping("/app/community/topics/{topicId}")
    public R<Map<String, Object>> topicDetail(@PathVariable String topicId,
                                              @RequestParam(required = false) String sort,
                                              @RequestParam(required = false) String cursor,
                                              @RequestParam(required = false) Integer limit,
                                              HttpServletRequest request) {
        return R.ok(communityService.topicDetail(topicId, sort, cursor, limit, AppAuth.userIdOrNull(request)));
    }

    /** API-APP-COMM-010 关注/取关话题。 */
    @PutMapping("/app/community/topics/{topicId}/follow")
    public R<Map<String, Object>> followTopic(@PathVariable String topicId,
                                              @RequestBody(required = false) Map<String, Object> body,
                                              HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(communityService.followTopic(userId, topicId, body));
    }

    /** API-APP-COMM-011 闪留学热点与热门搜索。 */
    @GetMapping("/app/community/hot")
    public R<Map<String, Object>> hot() {
        return R.ok(communityService.hot());
    }

    /** API-APP-COMM-012 举报帖子/评论/用户/话题。 */
    @PostMapping("/app/community/reports")
    public R<Map<String, Object>> report(@RequestBody(required = false) Map<String, Object> body,
                                         HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(communityService.report(userId, body));
    }

    /** API-APP-COMM-013 违规下架申诉（7 天内）。 */
    @PostMapping("/app/community/appeals")
    public R<Map<String, Object>> appeal(@RequestBody(required = false) Map<String, Object> body,
                                         HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(communityService.appeal(userId, body));
    }
}