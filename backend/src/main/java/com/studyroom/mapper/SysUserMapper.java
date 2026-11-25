package com.studyroom.mapper;

import com.studyroom.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 用户数据访问接口
 * 提供用户表(sys_user)的增删改查操作
 */
@Mapper
public interface SysUserMapper {

    /**
     * 根据用户名查询用户（用于登录验证）
     * @param username 用户名
     * @return 用户信息
     */
    SysUser findByUsername(@Param("username") String username);

    /**
     * 根据ID查询用户（关联角色名称）
     * @param id 用户ID
     * @return 用户信息
     */
    SysUser findById(@Param("id") Integer id);

    /**
     * 分页查询用户列表（支持条件筛选，关联角色名称）
     * @param username 用户名（模糊匹配）
     * @param realName 真实姓名（模糊匹配）
     * @param status 状态
     * @param roleId 角色ID
     * @return 用户列表
     */
    List<SysUser> findList(@Param("username") String username,
                           @Param("realName") String realName,
                           @Param("status") Integer status,
                           @Param("roleId") Integer roleId);

    /**
     * 新增用户
     * @param user 用户信息
     * @return 影响行数
     */
    int insert(SysUser user);

    /**
     * 更新用户信息
     * @param user 用户信息
     * @return 影响行数
     */
    int update(SysUser user);

    /**
     * 更新用户状态
     * @param id 用户ID
     * @param status 新状态
     * @return 影响行数
     */
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    /**
     * 更新用户密码
     * @param id 用户ID
     * @param password 新密码（MD5加密后）
     * @return 影响行数
     */
    int updatePassword(@Param("id") Integer id, @Param("password") String password);

    /**
     * 删除用户
     * @param id 用户ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Integer id);

    /**
     * 根据用户名和邮箱查询用户（用于密码重置验证）
     */
    SysUser findByUsernameAndEmail(@Param("username") String username, @Param("email") String email);

    /**
     * 统计用户总数
     * @return 用户总数
     */
    int countTotal();

    /**
     * 统计今日新增用户数
     * @return 今日新增数
     */
    int countToday();

    /**
     * 统计最近7天每天的新增用户数
     * @return 日期和数量的列表
     */
    List<Map<String, Object>> countRecentDays();
}
