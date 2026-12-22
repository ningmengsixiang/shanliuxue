package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.system.domain.bo.ShlxSysUserCreateBo;
import org.dromara.system.domain.bo.ShlxSysUserDisableBo;
import org.dromara.system.domain.bo.ShlxSysUserResetPasswordBo;
import org.dromara.system.domain.bo.ShlxSysUserUpdateBo;
import org.dromara.system.domain.vo.ShlxSysUserDetailVo;
import org.dromara.system.domain.vo.ShlxSysUserDisableVo;
import org.dromara.system.domain.vo.ShlxSysUserItemVo;
import org.dromara.system.domain.vo.ShlxSysUserResetPasswordVo;
import org.dromara.system.service.ShlxSysUserService;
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
 * 闪留学后台账号接口（API-001-FIELDS-002 §4.1-4.6）。
 *
 * <p>6 个 operation：API-SYS-USER-LIST / CREATE / GET / UPDATE / DISABLE / RESET-PASSWORD；
 * 权限码 sys:user:view / sys:user:edit。模板既有 /system/user 不变。</p>
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/shlx/sys")
public class ShlxSysUserController {

    private final ShlxSysUserService userService;

    @SaCheckPermission("sys:user:view")
    @GetMapping("/users")
    public TableDataInfo<ShlxSysUserItemVo> list(
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String roleId,
        @RequestParam(required = false) Boolean mfaEnabled,
        @RequestParam(required = false) String createdAtFrom,
        @RequestParam(required = false) String createdAtTo,
        @RequestParam(required = false) Integer page,
        @RequestParam(required = false) Integer pageSize,
        @RequestParam(required = false) String sortBy,
        @RequestParam(required = false) String sortOrder) {
        return userService.list(keyword, status, roleId, mfaEnabled, createdAtFrom, createdAtTo,
            page, pageSize, sortBy, sortOrder);
    }

    @SaCheckPermission("sys:user:edit")
    @Log(title = "后台账号", businessType = BusinessType.INSERT,
        excludeParamNames = {"initialPassword", "phone"})
    @RepeatSubmit
    @PostMapping("/users")
    public R<ShlxSysUserDetailVo> create(@Validated @RequestBody ShlxSysUserCreateBo bo) {
        return R.ok(userService.create(bo));
    }

    @SaCheckPermission("sys:user:view")
    @GetMapping("/users/{id}")
    public R<ShlxSysUserDetailVo> get(@PathVariable String id) {
        return R.ok(userService.getDetail(parseId(id)));
    }

    @SaCheckPermission("sys:user:edit")
    @Log(title = "后台账号", businessType = BusinessType.UPDATE, excludeParamNames = {"phone"})
    @RepeatSubmit
    @PutMapping("/users/{id}")
    public R<ShlxSysUserDetailVo> update(@PathVariable String id,
                                         @Validated @RequestBody ShlxSysUserUpdateBo bo) {
        return R.ok(userService.update(parseId(id), bo));
    }

    @SaCheckPermission("sys:user:edit")
    @Log(title = "后台账号-停用", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PostMapping("/users/{id}/disable")
    public R<ShlxSysUserDisableVo> disable(@PathVariable String id,
                                           @Validated @RequestBody ShlxSysUserDisableBo bo) {
        return R.ok(userService.disable(parseId(id), bo));
    }

    @SaCheckPermission("sys:user:edit")
    @Log(title = "后台账号-重置密码", businessType = BusinessType.UPDATE,
        excludeParamNames = {"newPassword"})
    @RepeatSubmit
    @PostMapping("/users/{id}/reset-password")
    public R<ShlxSysUserResetPasswordVo> resetPassword(@PathVariable String id,
                                                       @Validated @RequestBody ShlxSysUserResetPasswordBo bo) {
        return R.ok(userService.resetPassword(parseId(id), bo));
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