package com.studyroom.service;

import com.studyroom.common.PageResult;
import com.studyroom.entity.Seat;

import java.util.List;

/**
 * 座位服务接口
 * 定义座位相关的业务逻辑方法
 */
public interface SeatService {

    /**
     * 分页查询座位列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param roomId 自习室ID
     * @param status 状态
     * @return 分页结果
     */
    PageResult<Seat> findList(Integer pageNum, Integer pageSize, Integer roomId, Integer status);

    /**
     * 查询可用座位
     * @param roomId 自习室ID
     * @param reserveDate 预约日期
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 可用座位列表
     */
    List<Seat> findAvailable(Integer roomId, String reserveDate, String startTime, String endTime);

    /**
     * 根据ID查询座位
     * @param id 座位ID
     * @return 座位信息
     */
    Seat findById(Integer id);

    /**
     * 新增座位
     * @param seat 座位信息
     * @return 操作结果消息
     */
    String add(Seat seat);

    /**
     * 更新座位
     * @param seat 座位信息
     * @return 操作结果消息
     */
    String update(Seat seat);

    /**
     * 删除座位
     * @param id 座位ID
     * @return 操作结果消息
     */
    String delete(Integer id);
}
