package com.studyroom.mapper;

import com.studyroom.entity.Announcement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 公告数据访问接口
 * 提供公告表(announcement)的增删改查操作
 */
@Mapper
public interface AnnouncementMapper {

    /**
     * 分页查询公告列表（支持条件筛选，关联发布人姓名）
     * @param title 标题（模糊匹配）
     * @param status 状态
     * @return 公告列表
     */
    List<Announcement> findList(@Param("title") String title,
                                @Param("status") Integer status);

    /**
     * 根据ID查询公告
     * @param id 公告ID
     * @return 公告信息
     */
    Announcement findById(@Param("id") Integer id);

    /**
     * 新增公告
     * @param announcement 公告信息
     * @return 影响行数
     */
    int insert(Announcement announcement);

    /**
     * 更新公告
     * @param announcement 公告信息
     * @return 影响行数
     */
    int update(Announcement announcement);

    /**
     * 删除公告
     * @param id 公告ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Integer id);
}
