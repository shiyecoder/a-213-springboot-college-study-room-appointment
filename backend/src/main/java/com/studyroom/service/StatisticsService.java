package com.studyroom.service;

import java.util.Map;

/**
 * 统计数据服务接口
 * 提供系统各类统计数据的查询方法，用于首页仪表盘展示
 */
public interface StatisticsService {

    /**
     * 获取概览统计数据
     * 包括：总用户数、总自习室数、总预约数、今日预约数
     * @return 统计数据Map
     */
    Map<String, Object> getOverview();

    /**
     * 获取最近7天预约趋势
     * @return 包含日期列表和数量列表的Map
     */
    Map<String, Object> getReservationTrend();

    /**
     * 获取自习室使用率排名
     * @return 包含自习室名称列表和预约数量列表的Map
     */
    Map<String, Object> getRoomUsage();

    /**
     * 获取预约状态分布
     * @return 包含状态名称和数量的Map
     */
    Map<String, Object> getReservationStatus();

    /**
     * 获取用户活跃度趋势
     * @return 包含日期和用户活跃数据的Map
     */
    Map<String, Object> getUserActivity();

    /**
     * 获取时间段预约热度
     * @return 包含时间段和预约数量的Map
     */
    Map<String, Object> getTimeSlotHeat();

    /**
     * 获取签到统计数据
     * @return 包含各签到状态数量的Map
     */
    Map<String, Object> getCheckInStats();
}
