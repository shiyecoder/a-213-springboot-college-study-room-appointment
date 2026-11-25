package com.studyroom.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 留言实体类
 * 对应数据库表：message
 */
@Data
public class Message {

    /** 留言ID */
    private Integer id;

    /** 用户ID */
    private Integer userId;

    /** 留言标题 */
    private String title;

    /** 留言内容 */
    private String content;

    /** 回复内容 */
    private String reply;

    /** 回复人ID */
    private Integer replyUserId;

    /** 回复时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime replyTime;

    /** 状态：0-待回复，1-已回复 */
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
}
