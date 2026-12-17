package com.ruoyi.system.domain.dto;

import java.io.Serializable;

/**
 * 岗位批量分配用户参数（追加语义）
 * 
 * @author ruoyi
 */
public class SysUserPostAssignDto implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 目标岗位ID */
    private Long postId;

    /** 用户ID集合 */
    private Long[] userIds;

    public Long getPostId()
    {
        return postId;
    }

    public void setPostId(Long postId)
    {
        this.postId = postId;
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
