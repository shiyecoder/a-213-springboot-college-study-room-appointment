package com.studyroom.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 签到实体类
 * 对应数据库表：check_in
 */
@Data
public class CheckIn {

    /** 签到ID */
    private Integer id;

    /** 预约ID */
    private Integer reservationId;

    /** 用户ID */
    private Integer userId;

    /** 签到时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime checkInTime;

    /** 签退时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime checkOutTime;

    /** 状态：1-已签到，2-已签退，3-缺勤 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /* ========== 非数据库字段，用于关联查询显示 ========== */

    /** 用户名（关联查询） */
    private String username;

    /** 真实姓名（关联查询） */
    private String realName;

    /** 自习室名称（关联查询） */
    private String roomName;

    /** 座位编号（关联查询） */
    private String seatNumber;

    /** 预约日期（关联查询） */
    private String reserveDate;

    /** 预约开始时间（关联查询） */
    private String startTime;

    /** 预约结束时间（关联查询） */
    private String endTime;
}
