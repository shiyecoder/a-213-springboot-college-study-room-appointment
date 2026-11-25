package com.studyroom.mapper;

import com.studyroom.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单数据访问接口
 * 提供菜单表(sys_menu)的增删改查操作
 */
@Mapper
public interface SysMenuMapper {

    /**
     * 查询所有菜单列表
     * @return 菜单列表
     */
    List<SysMenu> findAll();

    /**
     * 根据角色ID查询菜单列表（用于动态侧边栏）
     * @param roleId 角色ID
     * @return 菜单列表
     */
    List<SysMenu> findByRoleId(@Param("roleId") Integer roleId);

    /**
     * 根据ID查询菜单
     * @param id 菜单ID
     * @return 菜单信息
     */
    SysMenu findById(@Param("id") Integer id);

    /**
     * 新增菜单
     * @param menu 菜单信息
     * @return 影响行数
     */
    int insert(SysMenu menu);

    /**
     * 更新菜单
     * @param menu 菜单信息
     * @return 影响行数
     */
    int update(SysMenu menu);

    /**
     * 删除菜单
     * @param id 菜单ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Integer id);

    /**
     * 根据父菜单ID查询子菜单数量
     * @param parentId 父菜单ID
     * @return 子菜单数量
     */
    int countByParentId(@Param("parentId") Integer parentId);
}
