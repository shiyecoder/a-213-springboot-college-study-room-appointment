package com.studyroom.mapper;

import com.studyroom.entity.CheckIn;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 签到数据访问接口
 * 提供签到表(check_in)的增删改查操作
 */
@Mapper
public interface CheckInMapper {

    /**
     * 分页查询签到列表（支持条件筛选）
     * 关联用户名、预约信息、自习室名称、座位编号
     * @param userId 用户ID
     * @param status 状态
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 签到列表
     */
    List<CheckIn> findList(@Param("userId") Integer userId,
                           @Param("status") Integer status,
                           @Param("startDate") String startDate,
                           @Param("endDate") String endDate);

    /**
     * 根据ID查询签到详情
     * @param id 签到ID
     * @return 签到详情
     */
    CheckIn findById(@Param("id") Integer id);

    /**
     * 根据预约ID查询签到记录
     * @param reservationId 预约ID
     * @return 签到记录
     */
    CheckIn findByReservationId(@Param("reservationId") Integer reservationId);

    /**
     * 新增签到记录
     * @param checkIn 签到信息
     * @return 影响行数
     */
    int insert(CheckIn checkIn);

    /**
     * 更新签到记录
     * @param checkIn 签到信息
     * @return 影响行数
     */
    int update(CheckIn checkIn);

    /**
     * 更新签到状态
     * @param id 签到ID
     * @param status 新状态
     * @return 影响行数
     */
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    /**
     * 统计签到数据（各状态数量）
     * @return 状态和数量的列表
     */
    List<Map<String, Object>> countByStatus();
}
