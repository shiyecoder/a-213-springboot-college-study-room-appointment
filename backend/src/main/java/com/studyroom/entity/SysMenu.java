package com.studyroom.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统菜单实体类
 * 对应数据库表：sys_menu
 */
@Data
public class SysMenu {

    /** 菜单ID */
    private Integer id;

    /** 菜单名称 */
    private String menuName;

    /** 父菜单ID（0表示顶级菜单） */
    private Integer parentId;

    /** 路由路径 */
    private String path;

    /** 组件路径 */
    private String component;

    /** 菜单图标 */
    private String icon;

    /** 排序号（越小越靠前） */
    private Integer sortOrder;

    /** 是否可见：0-隐藏，1-显示 */
    private Integer visible;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /* ========== 非数据库字段 ========== */

    /** 子菜单列表（用于构建树形结构） */
    private List<SysMenu> children;
}
