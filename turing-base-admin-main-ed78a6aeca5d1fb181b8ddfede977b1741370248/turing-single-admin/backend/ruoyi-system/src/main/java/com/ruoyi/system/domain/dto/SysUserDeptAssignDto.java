package com.ruoyi.system.domain.dto;

import java.io.Serializable;

/**
 * 部门批量分配用户参数（调入部门）
 * 
 * @author ruoyi
 */
public class SysUserDeptAssignDto implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 目标部门ID */
    private Long deptId;

    /** 用户ID集合 */
    private Long[] userIds;

    public Long getDeptId()
    {
        return deptId;
    }

    public void setDeptId(Long deptId)
    {
        this.deptId = deptId;
    }

    public Long[] getUserIds()
    {
        return userIds;
    }

    public void setUserIds(Long[] userIds)
    {
        this.userIds = userIds;
    }
}
