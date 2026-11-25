package com.studyroom.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.studyroom.common.PageResult;
import com.studyroom.entity.SysRole;
import com.studyroom.mapper.SysRoleMapper;
import com.studyroom.mapper.SysRoleMenuMapper;
import com.studyroom.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色服务实现类
 * 实现角色相关的业务逻辑
 */
@Service
public class SysRoleServiceImpl implements SysRoleService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    /**
     * 分页查询角色列表
     */
    @Override
    public PageResult<SysRole> findList(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysRole> list = sysRoleMapper.findList();
        PageInfo<SysRole> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 查询所有角色（用于下拉选择）
     */
    @Override
    public List<SysRole> findAll() {
        return sysRoleMapper.findAll();
    }

    /**
     * 根据ID查询角色
     */
    @Override
    public SysRole findById(Integer id) {
        return sysRoleMapper.findById(id);
    }

    /**
     * 新增角色
     */
    @Override
    public String add(SysRole role) {
        sysRoleMapper.insert(role);
        return null;
    }

    /**
     * 更新角色
     */
    @Override
    public String update(SysRole role) {
        sysRoleMapper.update(role);
        return null;
    }

    /**
     * 删除角色
     */
    @Override
    public String delete(Integer id) {
        sysRoleMapper.deleteById(id);
        return null;
    }

    /**
     * 获取角色已分配的菜单ID列表
     */
    @Override
    public List<Integer> getMenuIds(Integer roleId) {
        return sysRoleMenuMapper.findMenuIdsByRoleId(roleId);
    }

    /**
     * 给角色分配菜单
     * 先删除原有关联，再批量插入新关联（事务操作）
     */
    @Override
    @Transactional
    public String assignMenus(Integer roleId, List<Integer> menuIds) {
        /* 先删除角色原有的菜单关联 */
        sysRoleMenuMapper.deleteByRoleId(roleId);
        /* 如果有新的菜单ID，批量插入 */
        if (menuIds != null && !menuIds.isEmpty()) {
            sysRoleMenuMapper.batchInsert(roleId, menuIds);
        }
        return null;
    }
}
