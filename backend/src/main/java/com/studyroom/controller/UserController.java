package com.studyroom.controller;

import com.studyroom.common.Constants;
import com.studyroom.common.PageResult;
import com.studyroom.common.Result;
import com.studyroom.entity.SysUser;
import com.studyroom.service.SysUserService;
import com.studyroom.utils.FileUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * 用户管理控制器
 * 处理用户的增删改查、状态管理、密码修改、头像上传等请求
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private SysUserService sysUserService;

    /** 文件上传路径 */
    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 分页查询用户列表
     * 支持按用户名、真实姓名、状态、角色ID筛选
     */
    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer roleId) {
        PageResult<SysUser> pageResult = sysUserService.findList(pageNum, pageSize, username, realName, status, roleId);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询用户
     * @param id 用户ID
     */
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Integer id) {
        SysUser user = sysUserService.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }

    /**
     * 新增用户
     * @param user 用户信息
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody SysUser user) {
        String errorMsg = sysUserService.add(user);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 更新用户信息
     * @param user 用户信息
     */
    @PutMapping("/update")
    public Result<Void> update(@RequestBody SysUser user) {
        String errorMsg = sysUserService.update(user);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 切换用户状态（启用/禁用）
     * @param id 用户ID
     */
    @PutMapping("/status/{id}")
    public Result<Void> toggleStatus(@PathVariable Integer id) {
        String errorMsg = sysUserService.toggleStatus(id);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 审核用户（通过/拒绝注册申请）
     * @param id 用户ID
     * @param params 包含status字段：1-通过，2-拒绝
     */
    @PutMapping("/audit/{id}")
    public Result<Void> audit(@PathVariable Integer id, @RequestBody Map<String, Integer> params) {
        Integer status = params.get("status");
        String errorMsg = sysUserService.audit(id, status);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 删除用户
     * @param id 用户ID
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        String errorMsg = sysUserService.delete(id);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 修改密码
     * 需要验证原密码
     * @param params 包含oldPassword和newPassword字段
     * @param session HTTP会话
     */
    @PutMapping("/updatePassword")
    public Result<Void> updatePassword(@RequestBody Map<String, String> params, HttpSession session) {
        Integer userId = (Integer) session.getAttribute(Constants.SESSION_USER_ID);
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        String errorMsg = sysUserService.updatePassword(userId, oldPassword, newPassword);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 更新个人资料
     * 只能修改自己的个人信息
     * @param user 个人资料信息
     * @param session HTTP会话
     */
    @PutMapping("/updateProfile")
    public Result<Void> updateProfile(@RequestBody SysUser user, HttpSession session) {
        Integer userId = (Integer) session.getAttribute(Constants.SESSION_USER_ID);
        user.setId(userId);
        String errorMsg = sysUserService.updateProfile(user);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 上传用户头像
     * @param file 头像图片文件
     * @param session HTTP会话
     * @return 头像访问路径
     */
    @PostMapping("/uploadAvatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file, HttpSession session) {
        try {
            String filePath = FileUtil.upload(file, uploadPath);
            /* 更新用户头像路径 */
            Integer userId = (Integer) session.getAttribute(Constants.SESSION_USER_ID);
            SysUser user = new SysUser();
            user.setId(userId);
            user.setAvatar(filePath);
            sysUserService.updateProfile(user);
            return Result.success("上传成功", filePath);
        } catch (IOException e) {
            return Result.error("头像上传失败：" + e.getMessage());
        }
    }
}
