package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.system.service.ShlxHotSearchService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 闪留学管理端-搜索热词配置接口（API-001-FIELDS-004 §3.36–3.37）：
 * API-HOT-SEARCH-GET / API-HOT-SEARCH-UPDATE。
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/shlx/hot-searches")
public class ShlxHotSearchController {

    private final ShlxHotSearchService service;

    /** API-HOT-SEARCH-GET 查询搜索热词配置（scene 可选：global / community / mall）。 */
    @SaCheckPermission("content:hot:view")
    @GetMapping
    public R<Map<String, Object>> get(@RequestParam(required = false) String scene) {
        return R.ok(service.get(scene));
    }

    /** API-HOT-SEARCH-UPDATE 全量覆盖保存搜索热词配置。 */
    @SaCheckPermission("content:hot:edit")
    @Log(title = "搜索热词配置", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping
    public R<Map<String, Object>> update(@RequestBody Map<String, Object> body) {
        return R.ok(service.update(body));
    }
}