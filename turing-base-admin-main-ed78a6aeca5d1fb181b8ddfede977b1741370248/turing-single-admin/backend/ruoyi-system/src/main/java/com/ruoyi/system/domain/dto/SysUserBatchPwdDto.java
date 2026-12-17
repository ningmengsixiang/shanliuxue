package com.ruoyi.system.domain.dto;

import java.io.Serializable;

/**
 * 批量重置用户密码参数
 * 
 * @author ruoyi
 */
public class SysUserBatchPwdDto implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 用户ID集合 */
    private Long[] userIds;

    /** 新密码（已加密） */
    private String password;

    public Long[] getUserIds()
    {
        return userIds;
    }

    public void setUserIds(Long[] userIds)
    {
        this.userIds = userIds;
    }

    public String getPassword()
    {
        return password;
    }

    public void setPassword(String password)
    {
        this.password = password;
    }
}
