package com.studyroom.controller;

import com.studyroom.common.Constants;
import com.studyroom.common.Result;
import com.studyroom.entity.SysMenu;
import com.studyroom.service.SysMenuService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单管理控制器
 * 处理菜单的增删改查、获取用户菜单等请求
 */
@RestController
@RequestMapping("/api/menu")
public class MenuController {

    @Autowired
    private SysMenuService sysMenuService;

    /**
     * 获取所有菜单列表（树形结构）
     * 用于菜单管理页面
     */
    @GetMapping("/list")
    public Result<List<SysMenu>> list() {
        List<SysMenu> menus = sysMenuService.findAllTree();
        return Result.success(menus);
    }

    /**
     * 获取当前用户的菜单（树形结构）
     * 根据用户角色返回对应的菜单，用于动态侧边栏
     * @param session HTTP会话
     */
    @GetMapping("/user")
    public Result<List<SysMenu>> userMenus(HttpSession session) {
        Integer roleId = (Integer) session.getAttribute(Constants.SESSION_ROLE_ID);
        List<SysMenu> menus = sysMenuService.findByRoleId(roleId);
        return Result.success(menus);
    }

    /**
     * 根据ID查询菜单
     * @param id 菜单ID
     */
    @GetMapping("/{id}")
    public Result<SysMenu> getById(@PathVariable Integer id) {
        SysMenu menu = sysMenuService.findById(id);
        if (menu == null) {
            return Result.error("菜单不存在");
        }
        return Result.success(menu);
    }

    /**
     * 新增菜单
     * @param menu 菜单信息
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody SysMenu menu) {
        String errorMsg = sysMenuService.add(menu);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 更新菜单
     * @param menu 菜单信息
     */
    @PutMapping("/update")
    public Result<Void> update(@RequestBody SysMenu menu) {
        String errorMsg = sysMenuService.update(menu);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 删除菜单
     * 如果存在子菜单则不允许删除
     * @param id 菜单ID
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        String errorMsg = sysMenuService.delete(id);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }
}
