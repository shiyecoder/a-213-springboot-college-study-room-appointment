package com.studyroom.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色菜单关联数据访问接口
 * 提供角色菜单关联表(sys_role_menu)的操作
 */
@Mapper
public interface SysRoleMenuMapper {

    /**
     * 根据角色ID查询已分配的菜单ID列表
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Integer> findMenuIdsByRoleId(@Param("roleId") Integer roleId);

    /**
     * 批量插入角色菜单关联
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     * @return 影响行数
     */
    int batchInsert(@Param("roleId") Integer roleId, @Param("menuIds") List<Integer> menuIds);

    /**
     * 根据角色ID删除所有关联
     * @param roleId 角色ID
     * @return 影响行数
     */
    int deleteByRoleId(@Param("roleId") Integer roleId);
}
