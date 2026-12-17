package com.ruoyi.system.domain.dto;

import java.io.Serializable;

/**
 * 批量分配用户角色参数（追加语义）
 * 
 * @author ruoyi
 */
public class SysUserBatchRoleDto implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 用户ID集合 */
    private Long[] userIds;

    /** 角色ID集合 */
    private Long[] roleIds;

    public Long[] getUserIds()
    {
        return userIds;
    }

    public void setUserIds(Long[] userIds)
    {
        this.userIds = userIds;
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
