package com.ruoyi.flowable.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.mapper.SysRoleMapper;
import com.ruoyi.system.mapper.SysUserMapper;

/**
 * 流程审批人动态解析(在 BPMN 中以表达式调用,流程运行到节点时实时计算)
 *
 * 用法示例(BPMN 设计器里给用户任务配置):
 *   固定到角色第一个人:  flowable:assignee="${flowAssignee.firstUserOfRole('deptLeader')}"
 *   角色内多人候选:      flowable:candidateUsers="${flowAssignee.candidateUsersOfRole('deptLeader')}"
 * 角色级候选(无需 bean): flowable:candidateGroups="deptLeader,hr" (填 RuoYi 角色权限字符,逗号分隔)
 *
 * 直接走 Mapper 而非 Service: 审批人解析是系统级行为,结果不能随"谁触发节点流转"的数据权限变化,
 * 否则同一节点会因办理人不同而解析出不同候选集。
 *
 * 也可按业务规则扩展方法(如按发起人部门查负责人),在表达式里直接调用。
 */
@Component("flowAssignee")
public class FlowAssigneeService
{
    @Autowired
    private SysRoleMapper roleMapper;
    @Autowired
    private SysUserMapper userMapper;

    /** 角色下第一个正常用户的登录名,找不到返回 null(节点会无人可办,需注意) */
    public String firstUserOfRole(String roleKey)
    {
        List<SysUser> users = usersOfRole(roleKey);
        return users.isEmpty() ? null : users.get(0).getUserName();
    }

    /** 角色下全部正常用户的登录名,逗号分隔(供 candidateUsers 使用) */
    public String candidateUsersOfRole(String roleKey)
    {
        return usersOfRole(roleKey).stream()
                .map(SysUser::getUserName)
                .collect(Collectors.joining(","));
    }

    /** 角色下全部正常用户的登录名列表(供会签多实例 collection 使用) */
    public List<String> usersOfRoleList(String roleKey)
    {
        return usersOfRole(roleKey).stream()
                .map(SysUser::getUserName)
                .collect(Collectors.toList());
    }

    private List<SysUser> usersOfRole(String roleKey)
    {
        if (StringUtils.isEmpty(roleKey))
        {
            return List.of();
        }
        SysRole query = new SysRole();
        query.setRoleKey(roleKey);
        SysRole role = roleMapper.selectRoleList(query).stream()
                .filter(r -> roleKey.equals(r.getRoleKey()))
                .findFirst()
                .orElse(null);
        if (role == null)
        {
            return List.of();
        }
        SysUser userQuery = new SysUser();
        userQuery.setRoleId(role.getRoleId());
        // selectAllocatedList 未返回 del_flag 列,只能以 status 过滤在职用户
        return userMapper.selectAllocatedList(userQuery).stream()
                .filter(u -> "0".equals(u.getStatus()))
                .collect(Collectors.toList());
    }
}
