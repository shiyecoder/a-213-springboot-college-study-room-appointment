package com.studyroom.service;

import com.studyroom.common.PageResult;
import com.studyroom.entity.Message;

/**
 * 留言服务接口
 * 定义留言相关的业务逻辑方法
 */
public interface MessageService {

    /**
     * 分页查询留言列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param userId 用户ID（为空则查所有）
     * @param title 标题
     * @param status 状态
     * @return 分页结果
     */
    PageResult<Message> findList(Integer pageNum, Integer pageSize, Integer userId, String title, Integer status);

    /**
     * 根据ID查询留言
     * @param id 留言ID
     * @return 留言信息
     */
    Message findById(Integer id);

    /**
     * 新增留言
     * @param message 留言信息
     * @return 操作结果消息
     */
    String add(Message message);

    /**
     * 回复留言
     * @param id 留言ID
     * @param reply 回复内容
     * @param replyUserId 回复人ID
     * @return 操作结果消息
     */
    String reply(Integer id, String reply, Integer replyUserId);

    /**
     * 删除留言
     * @param id 留言ID
     * @return 操作结果消息
     */
    String delete(Integer id);
}
