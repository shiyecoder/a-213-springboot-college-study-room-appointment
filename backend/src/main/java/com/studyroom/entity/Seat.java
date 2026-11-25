package com.studyroom.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 座位实体类
 * 对应数据库表：seat
 */
@Data
public class Seat {

    /** 座位ID */
    private Integer id;

    /** 所属自习室ID */
    private Integer roomId;

    /** 座位编号 */
    private String seatNumber;

    /** 是否有电源：0-无，1-有 */
    private Integer hasPower;

    /** 状态：0-不可用，1-可用 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /* ========== 非数据库字段 ========== */

    /** 所属自习室名称（关联查询） */
    private String roomName;
}
