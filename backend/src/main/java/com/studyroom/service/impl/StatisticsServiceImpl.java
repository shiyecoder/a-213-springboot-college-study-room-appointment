package com.studyroom.service.impl;

import com.studyroom.mapper.CheckInMapper;
import com.studyroom.mapper.ReservationMapper;
import com.studyroom.mapper.StudyRoomMapper;
import com.studyroom.mapper.SysUserMapper;
import com.studyroom.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 统计数据服务实现类
 * 从各数据表中汇总统计数据，用于首页仪表盘图表展示
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private StudyRoomMapper studyRoomMapper;

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private CheckInMapper checkInMapper;

    /**
     * 获取概览统计数据
     * 包括总用户数、总自习室数、总预约数、今日预约数
     */
    @Override
    public Map<String, Object> getOverview() {
        Map<String, Object> result = new HashMap<>();
        result.put("totalUsers", sysUserMapper.countTotal());
        result.put("totalRooms", studyRoomMapper.countTotal());
        result.put("totalReservations", reservationMapper.countTotal());
        result.put("todayReservations", reservationMapper.countToday());
        return result;
    }

    /**
     * 获取最近7天预约趋势
     * 返回日期列表和对应的预约数量列表
     */
    @Override
    public Map<String, Object> getReservationTrend() {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> data = reservationMapper.countRecentDays();
        List<String> dates = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        for (Map<String, Object> item : data) {
            dates.add(String.valueOf(item.get("date")));
            counts.add(((Number) item.get("count")).intValue());
        }
        result.put("dates", dates);
        result.put("counts", counts);
        return result;
    }

    /**
     * 获取自习室使用率排名
     * 按预约次数降序排列
     */
    @Override
    public Map<String, Object> getRoomUsage() {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> data = studyRoomMapper.roomUsageRanking();
        List<String> names = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        for (Map<String, Object> item : data) {
            names.add(String.valueOf(item.get("roomName")));
            Object countObj = item.get("reservationCount");
            counts.add(countObj != null ? ((Number) countObj).intValue() : 0);
        }
        result.put("names", names);
        result.put("counts", counts);
        return result;
    }

    /**
     * 获取预约状态分布
     * 统计各状态（待审核、已通过、已拒绝、已取消、已完成）的预约数量
     */
    @Override
    public Map<String, Object> getReservationStatus() {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> data = reservationMapper.countByStatus();
        // 状态映射：0-待审核 1-已通过 2-已拒绝 3-已取消 4-已完成
        String[] statusNames = {"待审核", "已通过", "已拒绝", "已取消", "已完成"};
        List<Map<String, Object>> pieData = new ArrayList<>();
        for (Map<String, Object> item : data) {
            int status = ((Number) item.get("status")).intValue();
            int count = ((Number) item.get("count")).intValue();
            Map<String, Object> pieItem = new HashMap<>();
            pieItem.put("name", status < statusNames.length ? statusNames[status] : "未知");
            pieItem.put("value", count);
            pieData.add(pieItem);
        }
        result.put("data", pieData);
        return result;
    }

    /**
     * 获取用户活跃度趋势
     * 返回最近7天每天的新增用户数
     */
    @Override
    public Map<String, Object> getUserActivity() {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> data = sysUserMapper.countRecentDays();
        List<String> dates = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        for (Map<String, Object> item : data) {
            dates.add(String.valueOf(item.get("date")));
            counts.add(((Number) item.get("count")).intValue());
        }
        result.put("dates", dates);
        result.put("counts", counts);
        return result;
    }

    /**
     * 获取时间段预约热度
     * 统计各时间段（08:00-10:00, 10:00-12:00等）的预约数量
     */
    @Override
    public Map<String, Object> getTimeSlotHeat() {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> data = reservationMapper.timeSlotHeat();
        List<String> timeSlots = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        for (Map<String, Object> item : data) {
            timeSlots.add(String.valueOf(item.get("timeSlot")));
            counts.add(((Number) item.get("count")).intValue());
        }
        result.put("timeSlots", timeSlots);
        result.put("counts", counts);
        return result;
    }

    /**
     * 获取签到统计数据
     * 统计各签到状态（未签到、已签到、已签退、缺勤）的数量
     */
    @Override
    public Map<String, Object> getCheckInStats() {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> data = checkInMapper.countByStatus();
        String[] statusNames = {"未签到", "已签到", "已签退", "缺勤"};
        List<Map<String, Object>> pieData = new ArrayList<>();
        for (Map<String, Object> item : data) {
            int status = ((Number) item.get("status")).intValue();
            int count = ((Number) item.get("count")).intValue();
            Map<String, Object> pieItem = new HashMap<>();
            pieItem.put("name", status < statusNames.length ? statusNames[status] : "未知");
            pieItem.put("value", count);
            pieData.add(pieItem);
        }
        result.put("data", pieData);
        return result;
    }
}
