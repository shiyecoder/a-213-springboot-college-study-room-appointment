package com.studyroom.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.studyroom.common.Constants;
import com.studyroom.common.PageResult;
import com.studyroom.entity.SysUser;
import com.studyroom.mapper.SysUserMapper;
import com.studyroom.service.SysUserService;
import com.studyroom.utils.Md5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户服务实现类
 * 实现用户相关的业务逻辑
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 用户登录
     * 验证用户名和密码，检查用户状态
     */
    @Override
    public SysUser login(String username, String password) {
        /* 根据用户名查询用户 */
        SysUser user = sysUserMapper.findByUsername(username);
        if (user == null) {
            return null;
        }
        /* 验证密码（MD5加密后比较） */
        if (!Md5Util.verify(password, user.getPassword())) {
            return null;
        }
        /* 登录成功，清除密码后返回 */
        user.setPassword(null);
        return user;
    }

    /**
     * 用户注册
     * 注册后状态为待审核(status=0)
     */
    @Override
    public String register(SysUser user) {
        /* 检查用户名是否已存在 */
        SysUser existUser = sysUserMapper.findByUsername(user.getUsername());
        if (existUser != null) {
            return "用户名已存在";
        }
        /* 设置默认值 */
        user.setPassword(Md5Util.md5(user.getPassword()));
        user.setRoleId(Constants.ROLE_USER);
        user.setStatus(Constants.USER_STATUS_PENDING);
        sysUserMapper.insert(user);
        return null;
    }

    /**
     * 分页查询用户列表
     * 使用PageHelper进行分页
     */
    @Override
    public PageResult<SysUser> findList(Integer pageNum, Integer pageSize, String username, String realName, Integer status, Integer roleId) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = sysUserMapper.findList(username, realName, status, roleId);
        /* 清除密码信息 */
        list.forEach(user -> user.setPassword(null));
        PageInfo<SysUser> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询用户
     */
    @Override
    public SysUser findById(Integer id) {
        SysUser user = sysUserMapper.findById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    /**
     * 新增用户
     * 密码使用MD5加密
     */
    @Override
    public String add(SysUser user) {
        /* 检查用户名是否已存在 */
        SysUser existUser = sysUserMapper.findByUsername(user.getUsername());
        if (existUser != null) {
            return "用户名已存在";
        }
        /* 如果未设置密码，使用默认密码 */
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            user.setPassword(Md5Util.md5(Constants.DEFAULT_PASSWORD));
        } else {
            user.setPassword(Md5Util.md5(user.getPassword()));
        }
        /* 默认状态为正常 */
        if (user.getStatus() == null) {
            user.setStatus(Constants.USER_STATUS_NORMAL);
        }
        sysUserMapper.insert(user);
        return null;
    }

    /**
     * 更新用户信息
     */
    @Override
    public String update(SysUser user) {
        /* 如果修改了用户名，检查是否重复 */
        if (user.getUsername() != null) {
            SysUser existUser = sysUserMapper.findByUsername(user.getUsername());
            if (existUser != null && !existUser.getId().equals(user.getId())) {
                return "用户名已存在";
            }
        }
        /* 不允许通过此接口修改密码 */
        user.setPassword(null);
        sysUserMapper.update(user);
        return null;
    }

    /**
     * 切换用户状态（启用/禁用）
     */
    @Override
    public String toggleStatus(Integer id) {
        SysUser user = sysUserMapper.findById(id);
        if (user == null) {
            return "用户不存在";
        }
        /* 在正常和禁用之间切换 */
        Integer newStatus = user.getStatus().equals(Constants.USER_STATUS_NORMAL) ?
                Constants.USER_STATUS_DISABLED : Constants.USER_STATUS_NORMAL;
        sysUserMapper.updateStatus(id, newStatus);
        return null;
    }

    /**
     * 审核用户
     * 将待审核用户设置为通过(1)或拒绝(2)
     */
    @Override
    public String audit(Integer id, Integer status) {
        SysUser user = sysUserMapper.findById(id);
        if (user == null) {
            return "用户不存在";
        }
        sysUserMapper.updateStatus(id, status);
        return null;
    }

    /**
     * 删除用户
     */
    @Override
    public String delete(Integer id) {
        sysUserMapper.deleteById(id);
        return null;
    }

    /**
     * 修改密码
     * 需要验证旧密码
     */
    @Override
    public String updatePassword(Integer userId, String oldPassword, String newPassword) {
        SysUser user = sysUserMapper.findById(userId);
        if (user == null) {
            return "用户不存在";
        }
        /* 验证旧密码 */
        if (!Md5Util.verify(oldPassword, user.getPassword())) {
            return "原密码错误";
        }
        /* 更新为新密码 */
        sysUserMapper.updatePassword(userId, Md5Util.md5(newPassword));
        return null;
    }

    /**
     * 更新个人资料
     * 只能修改个人信息字段，不能修改角色和状态
     */
    @Override
    public String updateProfile(SysUser user) {
        /* 不允许修改角色和状态 */
        user.setRoleId(null);
        user.setStatus(null);
        user.setPassword(null);
        sysUserMapper.update(user);
        return null;
    }

    @Override
    public String resetPassword(String username, String email, String newPassword) {
        SysUser user = sysUserMapper.findByUsernameAndEmail(username, email);
        if (user == null) {
            return "用户名与邮箱不匹配";
        }
        sysUserMapper.updatePassword(user.getId(), Md5Util.md5(newPassword));
        return null;
    }
}
