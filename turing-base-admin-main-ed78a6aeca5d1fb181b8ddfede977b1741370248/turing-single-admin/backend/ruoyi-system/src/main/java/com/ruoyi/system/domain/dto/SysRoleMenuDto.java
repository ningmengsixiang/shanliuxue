package com.ruoyi.system.domain.dto;

import java.io.Serializable;

/**
 * 角色分配菜单参数（集合语义）
 * 
 * @author ruoyi
 */
public class SysRoleMenuDto implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 角色ID */
    private Long roleId;

    /** 该角色拥有的菜单ID集合 */
    private Long[] menuIds;

    public Long getRoleId()
    {
        return roleId;
    }

    public void setRoleId(Long roleId)
    {
        this.roleId = roleId;
    }

    public Long[] getMenuIds()
    {
        return menuIds;
    }

    public void setMenuIds(Long[] menuIds)
    {
        this.menuIds = menuIds;
    }
}
