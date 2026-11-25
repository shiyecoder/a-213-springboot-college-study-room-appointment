package com.studyroom.service;

import com.studyroom.common.PageResult;
import com.studyroom.entity.Complaint;

/**
 * 投诉服务接口
 * 定义投诉相关的业务逻辑方法
 */
public interface ComplaintService {

    /**
     * 分页查询投诉列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param userId 用户ID（为空则查所有）
     * @param title 标题
     * @param status 状态
     * @param targetType 目标类型
     * @return 分页结果
     */
    PageResult<Complaint> findList(Integer pageNum, Integer pageSize, Integer userId, String title, Integer status, String targetType);

    /**
     * 根据ID查询投诉
     * @param id 投诉ID
     * @return 投诉信息
     */
    Complaint findById(Integer id);

    /**
     * 新增投诉
     * @param complaint 投诉信息
     * @return 操作结果消息
     */
    String add(Complaint complaint);

    /**
     * 回复/处理投诉
     * @param id 投诉ID
     * @param reply 回复内容
     * @param replyUserId 回复人ID
     * @return 操作结果消息
     */
    String reply(Integer id, String reply, Integer replyUserId);

    /**
     * 更新投诉状态
     * @param id 投诉ID
     * @param status 新状态
     * @return 操作结果消息
     */
    String updateStatus(Integer id, Integer status);

    /**
     * 删除投诉
     * @param id 投诉ID
     * @return 操作结果消息
     */
    String delete(Integer id);
}
