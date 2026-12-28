package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.system.service.ShlxLectureService;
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
 * 闪留学管理端-科研讲座运营接口（API-001-FIELDS-004 §3.25–3.30）：
 * API-LECTURE-LIST / CREATE / GET / UPDATE / PUBLISH / OFFLINE。
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/shlx/lectures")
public class ShlxLectureController {

    private final ShlxLectureService service;

    /** API-LECTURE-LIST 科研讲座列表。 */
    @SaCheckPermission("content:lecture:view")
    @GetMapping
    public TableDataInfo<Map<String, Object>> list(
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String universityId,
        @RequestParam(required = false) String teacherId,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String publishedFrom,
        @RequestParam(required = false) String publishedTo,
        @RequestParam(required = false) String sortBy,
        @RequestParam(required = false) String sortOrder,
        @RequestParam(required = false) Integer page,
        @RequestParam(required = false) Integer pageSize) {
        return service.list(keyword, universityId, teacherId, status, publishedFrom, publishedTo, sortBy, sortOrder, page, pageSize);
    }

    /** API-LECTURE-CREATE 新建科研讲座（status=draft）。 */
    @SaCheckPermission("content:lecture:edit")
    @Log(title = "科研讲座", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        return R.ok(service.create(body));
    }

    /** API-LECTURE-GET 科研讲座详情。 */
    @SaCheckPermission("content:lecture:view")
    @GetMapping("/{id}")
    public R<Map<String, Object>> get(@PathVariable String id) {
        return R.ok(service.get(id));
    }

    /** API-LECTURE-UPDATE 编辑科研讲座。 */
    @SaCheckPermission("content:lecture:edit")
    @Log(title = "科研讲座", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping("/{id}")
    public R<Map<String, Object>> update(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return R.ok(service.update(id, body));
    }

    /** API-LECTURE-PUBLISH 发布科研讲座。 */
    @SaCheckPermission("content:lecture:publish")
    @Log(title = "科研讲座", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PostMapping("/{id}/publish")
    public R<Map<String, Object>> publish(@PathVariable String id,
                                          @RequestBody(required = false) Map<String, Object> body) {
        return R.ok(service.publish(id, body == null ? Map.of() : body));
    }

    /** API-LECTURE-OFFLINE 下线科研讲座。 */
    @SaCheckPermission("content:lecture:publish")
    @Log(title = "科研讲座", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PostMapping("/{id}/offline")
    public R<Map<String, Object>> offline(@PathVariable String id,
                                          @RequestBody(required = false) Map<String, Object> body) {
        return R.ok(service.offline(id, body == null ? Map.of() : body));
    }
}