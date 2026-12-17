package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.domain.vo.MenuAuthUserVo;

/**
 * 菜单授权 服务层
 * 
 * @author ruoyi
 */
public interface ISysMenuAuthService
{
    /**
     * 查询拥有指定菜单权限的角色ID集合
     * 
     * @param menuId 菜单ID
     * @return 角色ID集合
     */
    public List<Long> selectRoleIdsByMenuId(Long menuId);

    /**
     * 更新菜单的授权角色（集合语义，整集覆盖）
     * 
     * @param menuId 菜单ID
     * @param roleIds 拥有该菜单权限的角色ID集合
     */
    public void updateMenuAuthRoles(Long menuId, Long[] roleIds);

    /**
     * 查询拥有指定菜单权限的用户（含授予该菜单的角色名称）
     * 
     * @param user 当前用户（数据权限过滤）
     * @param menuId 菜单ID
     * @return 用户视图集合
     */
    public List<MenuAuthUserVo> selectMenuAuthUsers(SysUser user, Long menuId);
}
