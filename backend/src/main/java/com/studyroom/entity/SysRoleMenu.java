package com.studyroom.entity;

import lombok.Data;

/**
 * 角色菜单关联实体类
 * 对应数据库表：sys_role_menu
 */
@Data
public class SysRoleMenu {

    /** 主键ID */
    private Integer id;

    /** 角色ID */
    private Integer roleId;

    /** 菜单ID */
    private Integer menuId;
}
