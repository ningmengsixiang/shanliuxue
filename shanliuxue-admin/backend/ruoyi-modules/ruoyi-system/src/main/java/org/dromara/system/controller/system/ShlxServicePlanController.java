package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.system.service.ShlxServicePlanService;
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
 * 闪留学管理端-服务方案运营接口（API-001-FIELDS-004 §3.19–3.24）：
 * API-SERVICE-PLAN-LIST / CREATE / GET / UPDATE / PUBLISH / OFFLINE。
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/shlx/service-plans")
public class ShlxServicePlanController {

    private final ShlxServicePlanService service;

    /** API-SERVICE-PLAN-LIST 服务方案列表。 */
    @SaCheckPermission("content:plan:view")
    @GetMapping
    public TableDataInfo<Map<String, Object>> list(
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String countryCode,
        @RequestParam(required = false) String applyStage,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String sortBy,
        @RequestParam(required = false) String sortOrder,
        @RequestParam(required = false) Integer page,
        @RequestParam(required = false) Integer pageSize) {
        return service.list(keyword, countryCode, applyStage, status, sortBy, sortOrder, page, pageSize);
    }

    /** API-SERVICE-PLAN-CREATE 新建服务方案（status=draft）。 */
    @SaCheckPermission("content:plan:edit")
    @Log(title = "服务方案", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        return R.ok(service.create(body));
    }

    /** API-SERVICE-PLAN-GET 服务方案详情。 */
    @SaCheckPermission("content:plan:view")
    @GetMapping("/{id}")
    public R<Map<String, Object>> get(@PathVariable String id) {
        return R.ok(service.get(id));
    }

    /** API-SERVICE-PLAN-UPDATE 编辑服务方案。 */
    @SaCheckPermission("content:plan:edit")
    @Log(title = "服务方案", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping("/{id}")
    public R<Map<String, Object>> update(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return R.ok(service.update(id, body));
    }

    /** API-SERVICE-PLAN-PUBLISH 发布服务方案。 */
    @SaCheckPermission("content:plan:publish")
    @Log(title = "服务方案", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PostMapping("/{id}/publish")
    public R<Map<String, Object>> publish(@PathVariable String id,
                                          @RequestBody(required = false) Map<String, Object> body) {
        return R.ok(service.publish(id, body == null ? Map.of() : body));
    }

    /** API-SERVICE-PLAN-OFFLINE 下线服务方案。 */
    @SaCheckPermission("content:plan:publish")
    @Log(title = "服务方案", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PostMapping("/{id}/offline")
    public R<Map<String, Object>> offline(@PathVariable String id,
                                          @RequestBody(required = false) Map<String, Object> body) {
        return R.ok(service.offline(id, body == null ? Map.of() : body));
    }
}