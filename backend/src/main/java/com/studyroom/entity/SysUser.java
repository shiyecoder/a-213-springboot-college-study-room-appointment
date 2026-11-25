package com.studyroom.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统用户实体类
 * 对应数据库表：sys_user
 */
@Data
public class SysUser {

    /** 用户ID */
    private Integer id;

    /** 用户名（登录账号） */
    private String username;

    /** 密码（MD5加密存储） */
    private String password;

    /** 真实姓名 */
    private String realName;

    /** 手机号码 */
    private String phone;

    /** 电子邮箱 */
    private String email;

    /** 头像路径 */
    private String avatar;

    /** 性别：0-未知，1-男，2-女 */
    private Integer gender;

    /** 角色ID：1-管理员，2-普通用户，3-工作人员 */
    private Integer roleId;

    /** 状态：0-待审核，1-正常，2-禁用 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    /* ========== 非数据库字段，用于关联查询显示 ========== */

    /** 角色名称（关联查询） */
    private String roleName;
}
