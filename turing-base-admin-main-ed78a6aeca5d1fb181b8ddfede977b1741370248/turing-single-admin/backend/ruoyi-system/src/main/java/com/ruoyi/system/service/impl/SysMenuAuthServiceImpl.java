package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.SysRoleMenu;
import com.ruoyi.system.domain.vo.MenuAuthUserVo;
import com.ruoyi.system.mapper.SysMenuMapper;
import com.ruoyi.system.mapper.SysRoleMenuMapper;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.service.ISysMenuAuthService;

/**
 * 菜单授权 服务层实现
 * 
 * @author ruoyi
 */
@Service
public class SysMenuAuthServiceImpl implements ISysMenuAuthService
{
    @Autowired
    private SysMenuMapper menuMapper;

    @Autowired
    private SysRoleMenuMapper roleMenuMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Override
    public List<Long> selectRoleIdsByMenuId(Long menuId)
    {
        return roleMenuMapper.selectRoleIdsByMenuId(menuId);
    }

    @Override
    @Transactional
    public void updateMenuAuthRoles(Long menuId, Long[] roleIds)
    {
        if (menuId == null || menuMapper.selectMenuById(menuId) == null)
        {
            throw new ServiceException("菜单不存在");
        }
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
        roleMenuMapper.deleteRoleMenuByMenuId(menuId);
        if (!roleList.isEmpty())
        {
            List<SysRoleMenu> list = new ArrayList<>();
            for (Long roleId : roleList)
            {
                SysRoleMenu roleMenu = new SysRoleMenu();
                roleMenu.setRoleId(roleId);
                roleMenu.setMenuId(menuId);
                list.add(roleMenu);
            }
            roleMenuMapper.batchRoleMenu(list);
        }
    }

    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<MenuAuthUserVo> selectMenuAuthUsers(SysUser user, Long menuId)
    {
        return userMapper.selectMenuAuthUsers(menuId, user);
    }
}
