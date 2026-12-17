package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.system.service.ShlxSystemParamService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 闪留学系统参数接口（API-SYS-PARAM-GET / API-SYS-PARAM-UPDATE）。
 * 权限码 sys:param:view / sys:param:edit；路径 /shlx/sys/params。
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/shlx/sys/params")
public class ShlxSysParamController {

    private final ShlxSystemParamService paramService;

    @SaCheckPermission("sys:param:view")
    @GetMapping
    public R<Map<String, Object>> get() {
        return R.ok(toResponse(paramService.readAll()));
    }

    @SaCheckPermission("sys:param:edit")
    @Log(title = "闪留学系统参数", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping
    public R<Map<String, Object>> update(@RequestBody Map<String, String> items) {
        paramService.updateAll(items);
        return R.ok(toResponse(paramService.readAll()));
    }

    private Map<String, Object> toResponse(Map<String, String> values) {
        java.util.List<Map<String, String>> items = new java.util.ArrayList<>();
        for (Map.Entry<String, String> e : values.entrySet()) {
            Map<String, String> item = new LinkedHashMap<>();
            item.put("paramKey", e.getKey());
            item.put("paramValue", e.getValue());
            items.add(item);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("items", items);
        data.put("total", items.size());
        return data;
    }
}