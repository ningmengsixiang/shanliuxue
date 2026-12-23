package org.dromara.system.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * RoleBrief 角色引用（API-001-FIELDS-002 §2.12）。
 */
@Data
public class ShlxRoleBriefVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String roleId;

    /** sys_role.role_key */
    private String roleCode;

    /** sys_role.role_name */
    private String roleName;
}