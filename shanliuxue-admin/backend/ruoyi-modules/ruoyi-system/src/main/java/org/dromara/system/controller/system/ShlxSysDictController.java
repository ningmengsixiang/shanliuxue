package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.system.domain.bo.ShlxDictItemCreateBo;
import org.dromara.system.domain.bo.ShlxDictItemUpdateBo;
import org.dromara.system.domain.bo.ShlxDictTypeCreateBo;
import org.dromara.system.domain.bo.ShlxDictTypeUpdateBo;
import org.dromara.system.domain.vo.ShlxDictItemVo;
import org.dromara.system.domain.vo.ShlxDictTypeVo;
import org.dromara.system.service.ShlxSysDictService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 闪留学数据字典接口（API-001-FIELDS-002 §5.1-5.7）。
 *
 * <p>7 个 operation：API-SYS-DICT-LIST / CREATE / GET / UPDATE 与
 * API-SYS-DICT-ITEM-GET / UPDATE / CREATE；权限码 sys:dict:view / sys:dict:edit。
 * 模板既有 /system/dict/type 与 /system/dict/data 不变。</p>
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/shlx/sys")
public class ShlxSysDictController {

    private final ShlxSysDictService dictService;

    @SaCheckPermission("sys:dict:view")
    @GetMapping("/dicts")
    public TableDataInfo<ShlxDictTypeVo> list(
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) Integer page,
        @RequestParam(required = false) Integer pageSize,
        @RequestParam(required = false) String sortBy,
        @RequestParam(required = false) String sortOrder) {
        return dictService.listDicts(keyword, status, page, pageSize, sortBy, sortOrder);
    }

    @SaCheckPermission("sys:dict:view")
    @GetMapping("/dicts/{id}")
    public R<ShlxDictTypeVo> get(@PathVariable String id) {
        return R.ok(dictService.getDict(parseId(id)));
    }

    @SaCheckPermission("sys:dict:edit")
    @Log(title = "字典类型", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping("/dicts")
    public R<ShlxDictTypeVo> create(@Validated @RequestBody ShlxDictTypeCreateBo bo) {
        return R.ok(dictService.createDict(bo));
    }

    @SaCheckPermission("sys:dict:edit")
    @Log(title = "字典类型", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping("/dicts/{id}")
    public R<ShlxDictTypeVo> update(@PathVariable String id,
                                    @Validated @RequestBody ShlxDictTypeUpdateBo bo) {
        return R.ok(dictService.updateDict(parseId(id), bo));
    }

    @SaCheckPermission("sys:dict:view")
    @GetMapping("/dict-items/{id}")
    public R<ShlxDictItemVo> getItem(@PathVariable String id) {
        return R.ok(dictService.getItem(parseId(id)));
    }

    @SaCheckPermission("sys:dict:edit")
    @Log(title = "字典数据", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping("/dict-items/{id}")
    public R<ShlxDictItemVo> updateItem(@PathVariable String id,
                                        @Validated @RequestBody ShlxDictItemUpdateBo bo) {
        return R.ok(dictService.updateItem(parseId(id), bo));
    }

    @SaCheckPermission("sys:dict:edit")
    @Log(title = "字典数据", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping("/dict-items")
    public R<ShlxDictItemVo> createItem(@Validated @RequestBody ShlxDictItemCreateBo bo) {
        return R.ok(dictService.createItem(bo));
    }

    private Long parseId(String id) {
        if (id == null || !id.matches("\\d{1,19}")) {
            throw new ServiceException("id 必须为数字字符串", 40001);
        }
        try {
            return Long.valueOf(id);
        } catch (NumberFormatException e) {
            throw new ServiceException("id 必须为数字字符串", 40001);
        }
    }
}
