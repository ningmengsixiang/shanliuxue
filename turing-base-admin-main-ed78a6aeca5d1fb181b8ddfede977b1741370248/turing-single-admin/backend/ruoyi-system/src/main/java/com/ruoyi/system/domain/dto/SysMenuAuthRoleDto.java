package com.ruoyi.system.domain.dto;

import java.io.Serializable;

/**
 * 菜单授权角色参数（集合语义）
 * 
 * @author ruoyi
 */
public class SysMenuAuthRoleDto implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 菜单ID */
    private Long menuId;

    /** 拥有该菜单权限的角色ID集合 */
    private Long[] roleIds;

    public Long getMenuId()
    {
        return menuId;
    }

    public void setMenuId(Long menuId)
    {
        this.menuId = menuId;
    }

    public Long[] getRoleIds()
    {
        return roleIds;
    }

    public void setRoleIds(Long[] roleIds)
    {
        this.roleIds = roleIds;
    }
}
