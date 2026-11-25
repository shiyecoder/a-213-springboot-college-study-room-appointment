package com.studyroom.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 轮播图实体类
 * 对应数据库表：carousel
 */
@Data
public class Carousel {

    /** 轮播图ID */
    private Integer id;

    /** 标题 */
    private String title;

    /** 图片地址 */
    private String imageUrl;

    /** 点击跳转链接 */
    private String linkUrl;

    /** 排序（数值越小越靠前） */
    private Integer sortOrder;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}
