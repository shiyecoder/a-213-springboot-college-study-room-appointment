package com.studyroom.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 投诉实体类
 * 对应数据库表：complaint
 */
@Data
public class Complaint {

    /** 投诉ID */
    private Integer id;

    /** 用户ID（投诉人） */
    private Integer userId;

    /** 目标ID（被投诉的对象ID） */
    private Integer targetId;

    /** 目标类型：admin-管理员，staff-工作人员 */
    private String targetType;

    /** 投诉标题 */
    private String title;

    /** 投诉内容 */
    private String content;

    /** 回复内容 */
    private String reply;

    /** 回复人ID */
    private Integer replyUserId;

    /** 回复时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime replyTime;

    /** 状态：0-待处理，1-处理中，2-已处理，3-已关闭 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /* ========== 非数据库字段 ========== */

    /** 用户名（关联查询） */
    private String username;

    /** 真实姓名（关联查询） */
    private String realName;

    /** 回复人姓名（关联查询） */
    private String replyUserName;

    /** 被投诉人姓名（关联查询） */
    private String targetName;
}
