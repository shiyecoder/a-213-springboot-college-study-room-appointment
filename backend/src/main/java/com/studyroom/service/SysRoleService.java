package com.studyroom.service;

import com.studyroom.common.PageResult;
import com.studyroom.entity.SysRole;

import java.util.List;

/**
 * 角色服务接口
 * 定义角色相关的业务逻辑方法
 */
public interface SysRoleService {

    /**
     * 分页查询角色列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<SysRole> findList(Integer pageNum, Integer pageSize);

    /**
     * 查询所有角色（用于下拉选择）
     * @return 角色列表
     */
    List<SysRole> findAll();

    /**
     * 根据ID查询角色
     * @param id 角色ID
     * @return 角色信息
     */
    SysRole findById(Integer id);

    /**
     * 新增角色
     * @param role 角色信息
     * @return 操作结果消息
     */
    String add(SysRole role);

    /**
     * 更新角色
     * @param role 角色信息
     * @return 操作结果消息
     */
    String update(SysRole role);

    /**
     * 删除角色
     * @param id 角色ID
     * @return 操作结果消息
     */
    String delete(Integer id);

    /**
     * 获取角色已分配的菜单ID列表
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Integer> getMenuIds(Integer roleId);

    /**
     * 给角色分配菜单
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     * @return 操作结果消息
     */
    String assignMenus(Integer roleId, List<Integer> menuIds);
}
