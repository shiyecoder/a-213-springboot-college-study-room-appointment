package com.studyroom.service;

import com.studyroom.common.PageResult;
import com.studyroom.entity.Reservation;

/**
 * 预约服务接口
 * 定义预约相关的业务逻辑方法
 */
public interface ReservationService {

    /**
     * 分页查询预约列表（管理员/工作人员查看所有）
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param userId 用户ID
     * @param roomId 自习室ID
     * @param status 状态
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 分页结果
     */
    PageResult<Reservation> findList(Integer pageNum, Integer pageSize, Integer userId, Integer roomId, Integer status, String startDate, String endDate);

    /**
     * 根据ID查询预约详情
     * @param id 预约ID
     * @return 预约详情
     */
    Reservation findById(Integer id);

    /**
     * 创建预约
     * @param reservation 预约信息
     * @return 操作结果消息
     */
    String add(Reservation reservation);

    /**
     * 更新预约
     * @param reservation 预约信息
     * @return 操作结果消息
     */
    String update(Reservation reservation);

    /**
     * 审核预约
     * @param id 预约ID
     * @param status 审核状态
     * @return 操作结果消息
     */
    String audit(Integer id, Integer status);

    /**
     * 取消预约
     * @param id 预约ID
     * @return 操作结果消息
     */
    String cancel(Integer id);

    /**
     * 删除预约
     * @param id 预约ID
     * @return 操作结果消息
     */
    String delete(Integer id);
}
