package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.system.service.ShlxTopicService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 闪留学管理端-话题运营接口（API-001-FIELDS-004 §3.31–3.35）：
 * API-TOPIC-LIST / CREATE / GET / UPDATE / RECOMMEND。
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/shlx/topics")
public class ShlxTopicController {

    private final ShlxTopicService service;

    /** API-TOPIC-LIST 话题列表。 */
    @SaCheckPermission("ugc:topic:view")
    @GetMapping
    public TableDataInfo<Map<String, Object>> list(
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) Boolean isOfficial,
        @RequestParam(required = false) Boolean isRecommended,
        @RequestParam(required = false) String sortBy,
        @RequestParam(required = false) String sortOrder,
        @RequestParam(required = false) Integer page,
        @RequestParam(required = false) Integer pageSize) {
        return service.list(keyword, status, isOfficial, isRecommended, sortBy, sortOrder, page, pageSize);
    }

    /** API-TOPIC-CREATE 新建话题（status=draft，name 唯一）。 */
    @SaCheckPermission("ugc:topic:edit")
    @Log(title = "话题", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        return R.ok(service.create(body));
    }

    /** API-TOPIC-GET 话题详情。 */
    @SaCheckPermission("ugc:topic:view")
    @GetMapping("/{id}")
    public R<Map<String, Object>> get(@PathVariable String id) {
        return R.ok(service.get(id));
    }

    /** API-TOPIC-UPDATE 编辑话题。 */
    @SaCheckPermission("ugc:topic:edit")
    @Log(title = "话题", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping("/{id}")
    public R<Map<String, Object>> update(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return R.ok(service.update(id, body));
    }

    /** API-TOPIC-RECOMMEND 话题推荐 / 置顶 / 停用启用。 */
    @SaCheckPermission("ugc:topic:edit")
    @Log(title = "话题运营", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PostMapping("/{id}/recommend")
    public R<Map<String, Object>> recommend(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return R.ok(service.recommend(id, body));
    }
}