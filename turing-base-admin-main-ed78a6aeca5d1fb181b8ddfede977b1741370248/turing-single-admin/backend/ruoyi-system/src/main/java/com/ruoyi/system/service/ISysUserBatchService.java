package com.ruoyi.system.service;

/**
 * 用户批量操作 服务层
 * 
 * @author ruoyi
 */
public interface ISysUserBatchService
{
    /**
     * 批量重置用户密码
     * 
     * @param userIds 用户ID集合
     * @param password 加密后的新密码
     * @return 结果
     */
    public int resetPwdBatch(Long[] userIds, String password);

    /**
     * 批量追加用户角色（不动用户已有角色）
     * 
     * @param userIds 用户ID集合
     * @param roleIds 角色ID集合
     */
    public void authRoleAppend(Long[] userIds, Long[] roleIds);

    /**
     * 批量将用户调入指定部门
     * 
     * @param deptId 目标部门ID
     * @param userIds 用户ID集合
     */
    public void assignDept(Long deptId, Long[] userIds);

    /**
     * 批量追加用户岗位（不动用户已有岗位）
     * 
     * @param postId 目标岗位ID
     * @param userIds 用户ID集合
     */
    public void assignPost(Long postId, Long[] userIds);
}
