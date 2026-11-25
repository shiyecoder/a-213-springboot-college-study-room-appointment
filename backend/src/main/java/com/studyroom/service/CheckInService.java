package com.studyroom.service;

import com.studyroom.common.PageResult;
import com.studyroom.entity.CheckIn;

/**
 * 签到服务接口
 * 定义签到相关的业务逻辑方法
 */
public interface CheckInService {

    /**
     * 分页查询签到列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param userId 用户ID
     * @param status 状态
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 分页结果
     */
    PageResult<CheckIn> findList(Integer pageNum, Integer pageSize, Integer userId, Integer status, String startDate, String endDate);

    /**
     * 根据ID查询签到
     * @param id 签到ID
     * @return 签到信息
     */
    CheckIn findById(Integer id);

    /**
     * 签到
     * @param reservationId 预约ID
     * @param userId 用户ID
     * @return 操作结果消息
     */
    String checkIn(Integer reservationId, Integer userId);

    /**
     * 签退
     * @param reservationId 预约ID
     * @param userId 用户ID
     * @return 操作结果消息
     */
    String checkOut(Integer reservationId, Integer userId);

    /**
     * 更新签到状态
     * @param id 签到ID
     * @param status 新状态
     * @return 操作结果消息
     */
    String updateStatus(Integer id, Integer status);
}
