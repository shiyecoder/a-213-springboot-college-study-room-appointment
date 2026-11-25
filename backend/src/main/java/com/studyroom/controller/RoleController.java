package com.studyroom.controller;

import com.studyroom.common.PageResult;
import com.studyroom.common.Result;
import com.studyroom.entity.SysRole;
import com.studyroom.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 * 处理角色的增删改查、菜单分配等请求
 */
@RestController
@RequestMapping("/api/role")
public class RoleController {

    @Autowired
    private SysRoleService sysRoleService;

    /**
     * 分页查询角色列表
     */
    @GetMapping("/list")
    public Result<PageResult<SysRole>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<SysRole> pageResult = sysRoleService.findList(pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 查询所有角色（用于下拉选择）
     */
    @GetMapping("/all")
    public Result<List<SysRole>> all() {
        List<SysRole> list = sysRoleService.findAll();
        return Result.success(list);
    }

    /**
     * 根据ID查询角色
     * @param id 角色ID
     */
    @GetMapping("/{id}")
    public Result<SysRole> getById(@PathVariable Integer id) {
        SysRole role = sysRoleService.findById(id);
        if (role == null) {
            return Result.error("角色不存在");
        }
        return Result.success(role);
    }

    /**
     * 新增角色
     * @param role 角色信息
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody SysRole role) {
        String errorMsg = sysRoleService.add(role);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 更新角色
     * @param role 角色信息
     */
    @PutMapping("/update")
    public Result<Void> update(@RequestBody SysRole role) {
        String errorMsg = sysRoleService.update(role);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 删除角色
     * @param id 角色ID
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        String errorMsg = sysRoleService.delete(id);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 获取角色已分配的菜单ID列表
     * @param roleId 角色ID
     */
    @GetMapping("/menus/{roleId}")
    public Result<List<Integer>> getMenuIds(@PathVariable Integer roleId) {
        List<Integer> menuIds = sysRoleService.getMenuIds(roleId);
        return Result.success(menuIds);
    }

    /**
     * 给角色分配菜单
     * @param params 包含roleId和menuIds字段
     */
    @SuppressWarnings("unchecked")
    @PostMapping("/assignMenus")
    public Result<Void> assignMenus(@RequestBody Map<String, Object> params) {
        Integer roleId = (Integer) params.get("roleId");
        List<Integer> menuIds = (List<Integer>) params.get("menuIds");
        String errorMsg = sysRoleService.assignMenus(roleId, menuIds);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }
}
