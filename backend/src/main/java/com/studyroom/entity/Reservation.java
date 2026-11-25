package com.studyroom.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约实体类
 * 对应数据库表：reservation
 */
@Data
public class Reservation {

    /** 预约ID */
    private Integer id;

    /** 用户ID */
    private Integer userId;

    /** 自习室ID */
    private Integer roomId;

    /** 座位ID */
    private Integer seatId;

    /** 预约日期 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate reserveDate;

    /** 开始时间 */
    private String startTime;

    /** 结束时间 */
    private String endTime;

    /** 状态：0-待审核，1-已通过，2-已拒绝，3-已取消，4-已完成 */
    private Integer status;

    /** 备注说明 */
    private String remark;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    /* ========== 非数据库字段，用于关联查询显示 ========== */

    /** 用户名（关联查询） */
    private String username;

    /** 真实姓名（关联查询） */
    private String realName;

    /** 自习室名称（关联查询） */
    private String roomName;

    /** 座位编号（关联查询） */
    private String seatNumber;
}
