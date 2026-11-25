package com.studyroom.mapper;

import com.studyroom.entity.Seat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 座位数据访问接口
 * 提供座位表(seat)的增删改查操作
 */
@Mapper
public interface SeatMapper {

    /**
     * 分页查询座位列表（支持条件筛选，关联自习室名称）
     * @param roomId 自习室ID
     * @param status 状态
     * @return 座位列表
     */
    List<Seat> findList(@Param("roomId") Integer roomId,
                        @Param("status") Integer status);

    /**
     * 查询指定自习室在指定日期和时间段内的可用座位
     * @param roomId 自习室ID
     * @param reserveDate 预约日期
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 可用座位列表
     */
    List<Seat> findAvailable(@Param("roomId") Integer roomId,
                             @Param("reserveDate") String reserveDate,
                             @Param("startTime") String startTime,
                             @Param("endTime") String endTime);

    /**
     * 根据ID查询座位
     * @param id 座位ID
     * @return 座位信息
     */
    Seat findById(@Param("id") Integer id);

    /**
     * 新增座位
     * @param seat 座位信息
     * @return 影响行数
     */
    int insert(Seat seat);

    /**
     * 更新座位
     * @param seat 座位信息
     * @return 影响行数
     */
    int update(Seat seat);

    /**
     * 删除座位
     * @param id 座位ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Integer id);
}
