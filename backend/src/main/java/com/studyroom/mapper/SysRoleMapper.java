package com.studyroom.mapper;

import com.studyroom.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色数据访问接口
 * 提供角色表(sys_role)的增删改查操作
 */
@Mapper
public interface SysRoleMapper {

    /**
     * 查询所有角色列表（分页）
     * @return 角色列表
     */
    List<SysRole> findList();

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
    SysRole findById(@Param("id") Integer id);

    /**
     * 新增角色
     * @param role 角色信息
     * @return 影响行数
     */
    int insert(SysRole role);

    /**
     * 更新角色
     * @param role 角色信息
     * @return 影响行数
     */
    int update(SysRole role);

    /**
     * 删除角色
     * @param id 角色ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Integer id);
}
