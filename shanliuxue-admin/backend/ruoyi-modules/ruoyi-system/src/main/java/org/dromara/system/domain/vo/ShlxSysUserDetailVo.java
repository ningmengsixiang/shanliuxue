package org.dromara.system.domain.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

/**
 * 后台账号详情（API-001-FIELDS-002 §2.14 SysUserDetail）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShlxSysUserDetailVo extends ShlxSysUserItemVo {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 绑定角色 ID 列表，与 roles 一致 */
    private List<String> roleIds = new ArrayList<>();

    /** session_version；存量 NULL 读作 0 */
    private Integer sessionVersion;

    /** 完整手机号；仅有效 X-Sensitive-Token 时返回（本切片未接二次验证，暂为 null） */
    private String phone;
}