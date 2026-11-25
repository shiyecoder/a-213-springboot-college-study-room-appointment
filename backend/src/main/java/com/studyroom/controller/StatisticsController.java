package com.studyroom.controller;

import com.studyroom.common.Result;
import com.studyroom.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 统计数据控制器
 * 提供系统各类统计数据的接口，用于首页仪表盘和数据报表
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    /**
     * 获取概览统计数据
     * 包括总用户数、总自习室数、总预约数、今日预约数、今日新增用户数
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = statisticsService.getOverview();
        return Result.success(data);
    }

    /**
     * 获取最近7天预约趋势
     * 返回每天的预约数量，用于趋势图展示
     */
    @GetMapping("/reservationTrend")
    public Result<Map<String, Object>> reservationTrend() {
        Map<String, Object> data = statisticsService.getReservationTrend();
        return Result.success(data);
    }

    /**
     * 获取自习室使用率排名
     * 按预约次数从高到低排列前10个自习室
     */
    @GetMapping("/roomUsage")
    public Result<Map<String, Object>> roomUsage() {
        Map<String, Object> data = statisticsService.getRoomUsage();
        return Result.success(data);
    }

    /**
     * 获取预约状态分布
     * 统计各状态的预约数量，用于饼图展示
     */
    @GetMapping("/reservationStatus")
    public Result<Map<String, Object>> reservationStatus() {
        Map<String, Object> data = statisticsService.getReservationStatus();
        return Result.success(data);
    }

    /**
     * 获取用户活跃度趋势
     * 返回最近7天每天的新增用户数和活跃预约数
     */
    @GetMapping("/userActivity")
    public Result<Map<String, Object>> userActivity() {
        Map<String, Object> data = statisticsService.getUserActivity();
        return Result.success(data);
    }

    /**
     * 获取时间段预约热度
     * 统计各时间段的预约数量，用于热力图展示
     */
    @GetMapping("/timeSlotHeat")
    public Result<Map<String, Object>> timeSlotHeat() {
        Map<String, Object> data = statisticsService.getTimeSlotHeat();
        return Result.success(data);
    }

    /**
     * 获取签到统计数据
     * 统计已签到、已签退、缺勤的数量
     */
    @GetMapping("/checkInStats")
    public Result<Map<String, Object>> checkInStats() {
        Map<String, Object> data = statisticsService.getCheckInStats();
        return Result.success(data);
    }
}
