package com.studyroom.controller;

import com.studyroom.common.Constants;
import com.studyroom.common.Result;
import com.studyroom.entity.SysUser;
import com.studyroom.service.SysUserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * 处理用户登录、注册、登出等认证相关请求
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private SysUserService sysUserService;

    /**
     * 用户登录
     * 验证用户名和密码，成功后将用户信息存入Session
     * @param user 包含username和password的用户对象
     * @param session HTTP会话
     * @return 登录结果，成功返回用户信息
     */
    @PostMapping("/login")
    public Result<SysUser> login(@RequestBody SysUser user, HttpSession session) {
        SysUser loginUser = sysUserService.login(user.getUsername(), user.getPassword());
        if (loginUser == null) {
            return Result.error("用户名或密码错误");
        }
        /* 检查用户状态 */
        if (Constants.USER_STATUS_PENDING.equals(loginUser.getStatus())) {
            return Result.error("账号正在审核中，请耐心等待");
        }
        if (Constants.USER_STATUS_DISABLED.equals(loginUser.getStatus())) {
            return Result.error("账号已被禁用，请联系管理员");
        }
        /* 将用户ID和角色ID存入Session */
        session.setAttribute(Constants.SESSION_USER_ID, loginUser.getId());
        session.setAttribute(Constants.SESSION_ROLE_ID, loginUser.getRoleId());
        return Result.success("登录成功", loginUser);
    }

    /**
     * 用户注册
     * 注册后状态为待审核，需要管理员审核通过后才能登录
     * @param user 注册信息
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody SysUser user) {
        String errorMsg = sysUserService.register(user);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success("注册成功，请等待管理员审核", null);
    }

    /**
     * 重置密码（忘记密码）
     * 验证用户名和邮箱匹配后重置密码
     */
    @PostMapping("/resetPassword")
    public Result<Void> resetPassword(@RequestBody java.util.Map<String, String> params) {
        String username = params.get("username");
        String email = params.get("email");
        String newPassword = params.get("newPassword");
        if (username == null || email == null || newPassword == null) {
            return Result.error("参数不完整");
        }
        String errorMsg = sysUserService.resetPassword(username, email, newPassword);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success("密码重置成功", null);
    }

    /**
     * 用户登出
     * 清除Session中的用户信息
     * @param session HTTP会话
     * @return 登出结果
     */
    @PostMapping("/logout")
    public Result<Void> logout(HttpSession session) {
        session.invalidate();
        return Result.success("退出登录成功", null);
    }
}
