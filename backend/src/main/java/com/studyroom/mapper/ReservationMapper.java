package com.studyroom.mapper;

import com.studyroom.entity.Reservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 预约数据访问接口
 * 提供预约表(reservation)的增删改查操作
 */
@Mapper
public interface ReservationMapper {

    /**
     * 分页查询预约列表（管理员/工作人员查看所有，支持条件筛选）
     * 关联用户名、自习室名称、座位编号
     * @param userId 用户ID（为空则查所有）
     * @param roomId 自习室ID
     * @param status 状态
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 预约列表
     */
    List<Reservation> findList(@Param("userId") Integer userId,
                               @Param("roomId") Integer roomId,
                               @Param("status") Integer status,
                               @Param("startDate") String startDate,
                               @Param("endDate") String endDate);

    /**
     * 根据ID查询预约详情（关联用户名、自习室名称、座位编号）
     * @param id 预约ID
     * @return 预约详情
     */
    Reservation findById(@Param("id") Integer id);

    /**
     * 新增预约
     * @param reservation 预约信息
     * @return 影响行数
     */
    int insert(Reservation reservation);

    /**
     * 更新预约
     * @param reservation 预约信息
     * @return 影响行数
     */
    int update(Reservation reservation);

    /**
     * 更新预约状态
     * @param id 预约ID
     * @param status 新状态
     * @return 影响行数
     */
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    /**
     * 删除预约
     * @param id 预约ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Integer id);

    /**
     * 检查座位在指定日期和时间段是否已被预约
     * @param seatId 座位ID
     * @param reserveDate 预约日期
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param excludeId 排除的预约ID（编辑时排除自身）
     * @return 冲突的预约数量
     */
    int checkConflict(@Param("seatId") Integer seatId,
                      @Param("reserveDate") String reserveDate,
                      @Param("startTime") String startTime,
                      @Param("endTime") String endTime,
                      @Param("excludeId") Integer excludeId);

    /**
     * 统计预约总数
     * @return 预约总数
     */
    int countTotal();

    /**
     * 统计今日预约数
     * @return 今日预约数
     */
    int countToday();

    /**
     * 统计最近7天每天的预约数
     * @return 日期和数量的列表
     */
    List<Map<String, Object>> countRecentDays();

    /**
     * 统计各状态预约数量
     * @return 状态和数量的列表
     */
    List<Map<String, Object>> countByStatus();

    /**
     * 统计各时间段的预约热度
     * @return 时间段和数量的列表
     */
    List<Map<String, Object>> timeSlotHeat();
}
