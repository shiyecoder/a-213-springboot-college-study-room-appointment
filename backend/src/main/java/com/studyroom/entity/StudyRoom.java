package com.studyroom.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 自习室实体类
 * 对应数据库表：study_room
 */
@Data
public class StudyRoom {

    /** 自习室ID */
    private Integer id;

    /** 自习室名称 */
    private String roomName;

    /** 所在教学楼 */
    private String building;

    /** 所在楼层 */
    private Integer floor;

    /** 容纳人数 */
    private Integer capacity;

    /** 自习室描述 */
    private String description;

    /** 自习室图片路径 */
    private String image;

    /** 开放时间 */
    private String openTime;

    /** 关闭时间 */
    private String closeTime;

    /** 状态：0-关闭，1-开放 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;
}
