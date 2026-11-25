package com.studyroom.service;

import com.studyroom.common.PageResult;
import com.studyroom.entity.SysUser;

import java.util.Map;

/**
 * 用户服务接口
 * 定义用户相关的业务逻辑方法
 */
public interface SysUserService {

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录成功返回用户信息，失败返回null
     */
    SysUser login(String username, String password);

    /**
     * 用户注册
     * @param user 注册信息
     * @return 注册结果消息
     */
    String register(SysUser user);

    /**
     * 分页查询用户列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param username 用户名（模糊匹配）
     * @param realName 真实姓名（模糊匹配）
     * @param status 状态
     * @param roleId 角色ID
     * @return 分页结果
     */
    PageResult<SysUser> findList(Integer pageNum, Integer pageSize, String username, String realName, Integer status, Integer roleId);

    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户信息
     */
    SysUser findById(Integer id);

    /**
     * 新增用户
     * @param user 用户信息
     * @return 操作结果消息
     */
    String add(SysUser user);

    /**
     * 更新用户信息
     * @param user 用户信息
     * @return 操作结果消息
     */
    String update(SysUser user);

    /**
     * 切换用户状态（启用/禁用）
     * @param id 用户ID
     * @return 操作结果消息
     */
    String toggleStatus(Integer id);

    /**
     * 审核用户（通过/拒绝注册）
     * @param id 用户ID
     * @param status 审核状态：1-通过，2-拒绝
     * @return 操作结果消息
     */
    String audit(Integer id, Integer status);

    /**
     * 删除用户
     * @param id 用户ID
     * @return 操作结果消息
     */
    String delete(Integer id);

    /**
     * 修改密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 操作结果消息
     */
    String updatePassword(Integer userId, String oldPassword, String newPassword);

    /**
     * 更新个人资料
     * @param user 用户信息
     * @return 操作结果消息
     */
    String updateProfile(SysUser user);

    /**
     * 重置密码（忘记密码）
     * @param username 用户名
     * @param email 邮箱
     * @param newPassword 新密码
     * @return 错误消息，null表示成功
     */
    String resetPassword(String username, String email, String newPassword);
}
