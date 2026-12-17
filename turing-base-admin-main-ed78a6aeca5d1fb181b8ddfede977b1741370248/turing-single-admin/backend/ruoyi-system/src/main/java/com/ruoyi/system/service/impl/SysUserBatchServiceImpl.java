package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.SysUserPost;
import com.ruoyi.system.domain.SysUserRole;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.mapper.SysUserPostMapper;
import com.ruoyi.system.mapper.SysUserRoleMapper;
import com.ruoyi.system.service.ISysPostService;
import com.ruoyi.system.service.ISysRoleService;
import com.ruoyi.system.service.ISysUserBatchService;
import com.ruoyi.system.service.ISysUserService;

/**
 * 用户批量操作 服务层实现
 * 
 * @author ruoyi
 */
@Service
public class SysUserBatchServiceImpl implements ISysUserBatchService
{
    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysRoleService roleService;

    @Autowired
    private ISysPostService postService;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private SysUserPostMapper userPostMapper;

    @Override
    @Transactional
    public int resetPwdBatch(Long[] userIds, String password)
    {
        Set<Long> idSet = toIdSet(userIds, "请选择要重置密码的用户");
        for (Long userId : idSet)
        {
            SysUser user = new SysUser();
            user.setUserId(userId);
            userService.checkUserAllowed(user);
            userService.checkUserDataScope(userId);
        }
        int rows = 0;
        for (Long userId : idSet)
        {
            rows += userService.resetUserPwd(userId, password);
        }
        return rows;
    }

    @Override
    @Transactional
    public void authRoleAppend(Long[] userIds, Long[] roleIds)
    {
        Set<Long> idSet = toIdSet(userIds, "请选择要分配角色的用户");
        List<Long> roleList = new ArrayList<>();
        if (roleIds != null)
        {
            for (Long roleId : new LinkedHashSet<>(Arrays.asList(roleIds)))
            {
                if (roleId != null && roleId.longValue() != 1L)
                {
                    roleList.add(roleId);
                }
            }
        }
        if (roleList.isEmpty())
        {
            throw new ServiceException("不允许为普通用户分配超级管理员角色，请至少选择一个其他角色");
        }
        roleService.checkRoleDataScope(roleList.toArray(new Long[0]));
        checkUsers(idSet);
        List<SysUserRole> list = new ArrayList<>();
        for (Long userId : idSet)
        {
            for (Long roleId : roleList)
            {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                list.add(userRole);
            }
        }
        userRoleMapper.batchUserRoleIgnore(list);
    }

    @Override
    @Transactional
    public void assignDept(Long deptId, Long[] userIds)
    {
        if (deptId == null)
        {
            throw new ServiceException("请选择目标部门");
        }
        Set<Long> idSet = toIdSet(userIds, "请选择要调入部门的用户");
        checkUsers(idSet);
        userMapper.updateUserDeptBatch(deptId, idSet.toArray(new Long[0]));
    }

    @Override
    @Transactional
    public void assignPost(Long postId, Long[] userIds)
    {
        if (postId == null || postService.selectPostById(postId) == null)
        {
            throw new ServiceException("岗位不存在");
        }
        Set<Long> idSet = toIdSet(userIds, "请选择要分配岗位的用户");
        checkUsers(idSet);
        List<SysUserPost> list = new ArrayList<>();
        for (Long userId : idSet)
        {
            SysUserPost userPost = new SysUserPost();
            userPost.setUserId(userId);
            userPost.setPostId(postId);
            list.add(userPost);
        }
        userPostMapper.batchUserPostIgnore(list);
    }

    private Set<Long> toIdSet(Long[] ids, String emptyMessage)
    {
        Set<Long> idSet = new LinkedHashSet<>();
        if (ids != null)
        {
            for (Long id : ids)
            {
                if (id != null)
                {
                    idSet.add(id);
                }
            }
        }
        if (idSet.isEmpty())
        {
            throw new ServiceException(emptyMessage);
        }
        return idSet;
    }

    private void checkUsers(Set<Long> idSet)
    {
        for (Long userId : idSet)
        {
            SysUser user = new SysUser();
            user.setUserId(userId);
            userService.checkUserAllowed(user);
            userService.checkUserDataScope(userId);
        }
    }
}
