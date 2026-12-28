package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.system.service.ShlxAdminUgcService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** 管理端 UGC 审核域接口（22 op：热点配置 2、帖子 5、评论 2、院校讨论 2、敏感词 6、举报 3、申诉 2）。 */
@RestController
@RequiredArgsConstructor
public class ShlxAdminUgcController {

    private final ShlxAdminUgcService service;

    // ---- 热点配置
    @SaCheckPermission("content:hot:view")
    @GetMapping("/shlx/ugc-hot-spots")
    public R<Map<String, Object>> hotSpotsGet() { return R.ok(service.hotSpotsGet()); }

    @SaCheckPermission("content:hot:edit")
    @PutMapping("/shlx/ugc-hot-spots")
    public R<Map<String, Object>> hotSpotsSave(@RequestBody(required = false) Map<String, Object> body) { return R.ok(service.hotSpotsSave(body)); }

    // ---- 帖子
    @SaCheckPermission("ugc:post:view")
    @GetMapping("/shlx/posts")
    public TableDataInfo<Map<String, Object>> posts(@RequestParam(required = false) String reviewStatus,
                                                    @RequestParam(required = false) String categoryCode,
                                                    @RequestParam(required = false) String authorId,
                                                    @RequestParam(required = false) String keyword,
                                                    @RequestParam(required = false) String queueSource,
                                                    @RequestParam(required = false) String isFeatured,
                                                    @RequestParam(required = false) String cityCode,
                                                    @RequestParam(required = false) String dateFrom,
                                                    @RequestParam(required = false) String dateTo,
                                                    @RequestParam(required = false) Integer page,
                                                    @RequestParam(required = false) Integer pageSize) {
        return service.postList(reviewStatus, categoryCode, authorId, keyword, queueSource, isFeatured, cityCode, dateFrom, dateTo, page, pageSize);
    }

    @SaCheckPermission("ugc:post:view")
    @GetMapping("/shlx/posts/{id}")
    public R<Map<String, Object>> postGet(@PathVariable String id) { return R.ok(service.postDetail(id)); }

    @SaCheckPermission("ugc:post:moderate")
    @PostMapping("/shlx/posts/{id}/moderate")
    public R<Map<String, Object>> postModerate(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) {
        return R.ok(service.postModerate(id, body));
    }

    @SaCheckPermission("ugc:post:moderate")
    @PostMapping("/shlx/posts/batch-moderate")
    public R<Map<String, Object>> postBatchModerate(@RequestBody(required = false) Map<String, Object> body) {
        return R.ok(service.postBatchModerate(body));
    }

    @SaCheckPermission("ugc:post:feature")
    @PostMapping("/shlx/posts/{id}/feature")
    public R<Map<String, Object>> postFeature(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) {
        return R.ok(service.postFeature(id, body));
    }

    // ---- 评论
    @SaCheckPermission("ugc:comment:moderate")
    @GetMapping("/shlx/comments")
    public TableDataInfo<Map<String, Object>> comments(@RequestParam(required = false) String postId,
                                                       @RequestParam(required = false) String authorId,
                                                       @RequestParam(required = false) String reviewStatus,
                                                       @RequestParam(required = false) String keyword,
                                                       @RequestParam(required = false) String dateFrom,
                                                       @RequestParam(required = false) String dateTo,
                                                       @RequestParam(required = false) Integer page,
                                                       @RequestParam(required = false) Integer pageSize) {
        return service.commentList(postId, authorId, reviewStatus, keyword, dateFrom, dateTo, page, pageSize);
    }

    @SaCheckPermission("ugc:comment:moderate")
    @PostMapping("/shlx/comments/{id}/moderate")
    public R<Map<String, Object>> commentModerate(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) {
        return R.ok(service.commentModerate(id, body));
    }

    // ---- 院校讨论
    @SaCheckPermission("ugc:discussion:moderate")
    @GetMapping("/shlx/discussions")
    public TableDataInfo<Map<String, Object>> discussions(@RequestParam(required = false) String universityId,
                                                          @RequestParam(required = false) String categoryCode,
                                                          @RequestParam(required = false) String authorId,
                                                          @RequestParam(required = false) String reviewStatus,
                                                          @RequestParam(required = false) String keyword,
                                                          @RequestParam(required = false) String dateFrom,
                                                          @RequestParam(required = false) String dateTo,
                                                          @RequestParam(required = false) Integer page,
                                                          @RequestParam(required = false) Integer pageSize) {
        return service.discussionList(universityId, categoryCode, authorId, reviewStatus, keyword, dateFrom, dateTo, page, pageSize);
    }

    @SaCheckPermission("ugc:discussion:moderate")
    @PostMapping("/shlx/discussions/{id}/moderate")
    public R<Map<String, Object>> discussionModerate(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) {
        return R.ok(service.discussionModerate(id, body));
    }

    // ---- 敏感词
    @SaCheckPermission("ugc:sensitive:view")
    @GetMapping("/shlx/sensitive-words")
    public TableDataInfo<Map<String, Object>> sensitiveList(@RequestParam(required = false) String keyword,
                                                            @RequestParam(required = false) String level,
                                                            @RequestParam(required = false) String category,
                                                            @RequestParam(required = false) String status,
                                                            @RequestParam(required = false) String dateFrom,
                                                            @RequestParam(required = false) String dateTo,
                                                            @RequestParam(required = false) Integer page,
                                                            @RequestParam(required = false) Integer pageSize) {
        return service.sensitiveList(keyword, level, category, status, dateFrom, dateTo, page, pageSize);
    }

    @SaCheckPermission("ugc:sensitive:edit")
    @PostMapping("/shlx/sensitive-words")
    public R<Map<String, Object>> sensitiveCreate(@RequestBody(required = false) Map<String, Object> body) {
        return R.ok(service.sensitiveCreate(body));
    }

    @SaCheckPermission("ugc:sensitive:edit")
    @PostMapping("/shlx/sensitive-words/import")
    public R<Map<String, Object>> sensitiveImport(@RequestBody(required = false) Map<String, Object> body) {
        return R.ok(service.sensitiveImport(body));
    }

    @SaCheckPermission("ugc:sensitive:view")
    @GetMapping("/shlx/sensitive-words/{id}")
    public R<Map<String, Object>> sensitiveGet(@PathVariable String id) { return R.ok(service.sensitiveGet(id)); }

    @SaCheckPermission("ugc:sensitive:edit")
    @PutMapping("/shlx/sensitive-words/{id}")
    public R<Map<String, Object>> sensitiveUpdate(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) {
        return R.ok(service.sensitiveUpdate(id, body));
    }

    @SaCheckPermission("ugc:sensitive:edit")
    @DeleteMapping("/shlx/sensitive-words/{id}")
    public R<Map<String, Object>> sensitiveDelete(@PathVariable String id) { return R.ok(service.sensitiveDelete(id)); }

    // ---- 举报
    @SaCheckPermission("ugc:report:view")
    @GetMapping("/shlx/reports")
    public TableDataInfo<Map<String, Object>> reports(@RequestParam(required = false) String status,
                                                      @RequestParam(required = false) String targetType,
                                                      @RequestParam(required = false) String targetId,
                                                      @RequestParam(required = false) String reporterId,
                                                      @RequestParam(required = false) String reasonCode,
                                                      @RequestParam(required = false) String dateFrom,
                                                      @RequestParam(required = false) String dateTo,
                                                      @RequestParam(required = false) Integer page,
                                                      @RequestParam(required = false) Integer pageSize) {
        return service.reportList(status, targetType, targetId, reporterId, reasonCode, dateFrom, dateTo, page, pageSize);
    }

    @SaCheckPermission("ugc:report:view")
    @GetMapping("/shlx/reports/{id}")
    public R<Map<String, Object>> reportGet(@PathVariable String id) { return R.ok(service.reportGet(id)); }

    @SaCheckPermission("ugc:report:handle")
    @PostMapping("/shlx/reports/{id}/handle")
    public R<Map<String, Object>> reportHandle(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) {
        return R.ok(service.reportHandle(id, body));
    }

    // ---- 申诉
    @SaCheckPermission("ugc:appeal:view")
    @GetMapping("/shlx/appeals")
    public TableDataInfo<Map<String, Object>> appeals(@RequestParam(required = false) String status,
                                                      @RequestParam(required = false) String contentType,
                                                      @RequestParam(required = false) String appellantId,
                                                      @RequestParam(required = false) String dateFrom,
                                                      @RequestParam(required = false) String dateTo,
                                                      @RequestParam(required = false) String keyword,
                                                      @RequestParam(required = false) Integer page,
                                                      @RequestParam(required = false) Integer pageSize) {
        return service.appealList(status, contentType, appellantId, dateFrom, dateTo, keyword, page, pageSize);
    }

    @SaCheckPermission("ugc:appeal:review")
    @PostMapping("/shlx/appeals/{id}/review")
    public R<Map<String, Object>> appealReview(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) {
        return R.ok(service.appealReview(id, body));
    }
}
