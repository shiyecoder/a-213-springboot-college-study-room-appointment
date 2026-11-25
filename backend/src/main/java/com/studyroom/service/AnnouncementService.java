package com.studyroom.service;

import com.studyroom.common.PageResult;
import com.studyroom.entity.Announcement;

/**
 * 公告服务接口
 * 定义公告相关的业务逻辑方法
 */
public interface AnnouncementService {

    /**
     * 分页查询公告列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param title 标题
     * @param status 状态
     * @return 分页结果
     */
    PageResult<Announcement> findList(Integer pageNum, Integer pageSize, String title, Integer status);

    /**
     * 根据ID查询公告
     * @param id 公告ID
     * @return 公告信息
     */
    Announcement findById(Integer id);

    /**
     * 新增公告
     * @param announcement 公告信息
     * @return 操作结果消息
     */
    String add(Announcement announcement);

    /**
     * 更新公告
     * @param announcement 公告信息
     * @return 操作结果消息
     */
    String update(Announcement announcement);

    /**
     * 删除公告
     * @param id 公告ID
     * @return 操作结果消息
     */
    String delete(Integer id);
}
