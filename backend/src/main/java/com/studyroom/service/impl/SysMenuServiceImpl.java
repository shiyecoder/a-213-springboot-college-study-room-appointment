package com.studyroom.service.impl;

import com.studyroom.entity.SysMenu;
import com.studyroom.mapper.SysMenuMapper;
import com.studyroom.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单服务实现类
 * 实现菜单相关的业务逻辑，包括菜单树构建
 */
@Service
public class SysMenuServiceImpl implements SysMenuService {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    /**
     * 获取所有菜单（树形结构）
     * 将扁平的菜单列表构建为父子嵌套的树形结构
     */
    @Override
    public List<SysMenu> findAllTree() {
        List<SysMenu> allMenus = sysMenuMapper.findAll();
        return buildTree(allMenus);
    }

    /**
     * 根据角色ID获取菜单（树形结构）
     * 用于前端动态生成侧边栏菜单
     */
    @Override
    public List<SysMenu> findByRoleId(Integer roleId) {
        List<SysMenu> menus = sysMenuMapper.findByRoleId(roleId);
        return buildTree(menus);
    }

    /**
     * 根据ID查询菜单
     */
    @Override
    public SysMenu findById(Integer id) {
        return sysMenuMapper.findById(id);
    }

    /**
     * 新增菜单
     */
    @Override
    public String add(SysMenu menu) {
        sysMenuMapper.insert(menu);
        return null;
    }

    /**
     * 更新菜单
     */
    @Override
    public String update(SysMenu menu) {
        sysMenuMapper.update(menu);
        return null;
    }

    /**
     * 删除菜单
     * 如果存在子菜单则不允许删除
     */
    @Override
    public String delete(Integer id) {
        /* 检查是否有子菜单 */
        int childCount = sysMenuMapper.countByParentId(id);
        if (childCount > 0) {
            return "存在子菜单，不能删除";
        }
        sysMenuMapper.deleteById(id);
        return null;
    }

    /**
     * 将扁平菜单列表构建为树形结构
     * @param menus 扁平菜单列表
     * @return 树形菜单列表
     */
    private List<SysMenu> buildTree(List<SysMenu> menus) {
        /* 找出所有顶级菜单（parentId为0或null） */
        List<SysMenu> rootMenus = menus.stream()
                .filter(menu -> menu.getParentId() == null || menu.getParentId() == 0)
                .collect(Collectors.toList());

        /* 为每个顶级菜单递归设置子菜单 */
        rootMenus.forEach(rootMenu -> setChildren(rootMenu, menus));
        return rootMenus;
    }

    /**
     * 递归设置子菜单
     * @param parentMenu 父菜单
     * @param allMenus 所有菜单列表
     */
    private void setChildren(SysMenu parentMenu, List<SysMenu> allMenus) {
        List<SysMenu> children = allMenus.stream()
                .filter(menu -> parentMenu.getId().equals(menu.getParentId()))
                .collect(Collectors.toList());

        if (!children.isEmpty()) {
            parentMenu.setChildren(children);
            /* 递归处理每个子菜单的子菜单 */
            children.forEach(child -> setChildren(child, allMenus));
        } else {
            parentMenu.setChildren(new ArrayList<>());
        }
    }
}
