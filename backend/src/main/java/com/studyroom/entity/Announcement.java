package com.studyroom.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公告实体类
 * 对应数据库表：announcement
 */
@Data
public class Announcement {

    /** 公告ID */
    private Integer id;

    /** 公告标题 */
    private String title;

    /** 公告内容 */
    private String content;

    /** 发布人ID */
    private Integer publisherId;

    /** 状态：0-草稿，1-已发布 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    /* ========== 非数据库字段 ========== */

    /** 发布人姓名（关联查询） */
    private String publisherName;
}
