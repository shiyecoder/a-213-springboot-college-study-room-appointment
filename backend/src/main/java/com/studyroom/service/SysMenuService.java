package com.studyroom.service;

import com.studyroom.entity.SysMenu;

import java.util.List;

/**
 * 菜单服务接口
 * 定义菜单相关的业务逻辑方法
 */
public interface SysMenuService {

    /**
     * 获取所有菜单（树形结构）
     * @return 菜单树
     */
    List<SysMenu> findAllTree();

    /**
     * 根据角色ID获取菜单（树形结构，用于动态侧边栏）
     * @param roleId 角色ID
     * @return 菜单树
     */
    List<SysMenu> findByRoleId(Integer roleId);

    /**
     * 根据ID查询菜单
     * @param id 菜单ID
     * @return 菜单信息
     */
    SysMenu findById(Integer id);

    /**
     * 新增菜单
     * @param menu 菜单信息
     * @return 操作结果消息
     */
    String add(SysMenu menu);

    /**
     * 更新菜单
     * @param menu 菜单信息
     * @return 操作结果消息
     */
    String update(SysMenu menu);

    /**
     * 删除菜单
     * @param id 菜单ID
     * @return 操作结果消息
     */
    String delete(Integer id);
}
