package com.studyroom.common;

/**
 * 系统常量类
 * 定义系统中使用的所有常量值
 */
public class Constants {

    /** Session中存储的用户ID键名 */
    public static final String SESSION_USER_ID = "userId";

    /** Session中存储的角色ID键名 */
    public static final String SESSION_ROLE_ID = "roleId";

    /** 角色：管理员 */
    public static final Integer ROLE_ADMIN = 1;

    /** 角色：普通用户 */
    public static final Integer ROLE_USER = 2;

    /** 角色：工作人员 */
    public static final Integer ROLE_STAFF = 3;

    /** 用户状态：正常 */
    public static final Integer USER_STATUS_NORMAL = 1;

    /** 用户状态：待审核 */
    public static final Integer USER_STATUS_PENDING = 0;

    /** 用户状态：禁用 */
    public static final Integer USER_STATUS_DISABLED = 2;

    /** 通用状态：启用 */
    public static final Integer STATUS_ENABLE = 1;

    /** 通用状态：禁用 */
    public static final Integer STATUS_DISABLE = 0;

    /** 预约状态：待审核 */
    public static final Integer RESERVATION_PENDING = 0;

    /** 预约状态：已通过 */
    public static final Integer RESERVATION_APPROVED = 1;

    /** 预约状态：已拒绝 */
    public static final Integer RESERVATION_REJECTED = 2;

    /** 预约状态：已取消 */
    public static final Integer RESERVATION_CANCELLED = 3;

    /** 预约状态：已完成 */
    public static final Integer RESERVATION_COMPLETED = 4;

    /** 签到状态：已签到 */
    public static final Integer CHECKIN_STATUS_IN = 1;

    /** 签到状态：已签退 */
    public static final Integer CHECKIN_STATUS_OUT = 2;

    /** 签到状态：缺勤 */
    public static final Integer CHECKIN_STATUS_ABSENT = 3;

    /** 默认密码 */
    public static final String DEFAULT_PASSWORD = "123456";

    /** 默认头像 */
    public static final String DEFAULT_AVATAR = "/uploads/default-avatar.png";
}
