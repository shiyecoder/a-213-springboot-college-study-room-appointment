package com.studyroom.mapper;

import com.studyroom.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 留言数据访问接口
 * 提供留言表(message)的增删改查操作
 */
@Mapper
public interface MessageMapper {

    /**
     * 分页查询留言列表（支持条件筛选，关联用户名和回复人姓名）
     * @param userId 用户ID（为空则查所有）
     * @param title 标题（模糊匹配）
     * @param status 状态
     * @return 留言列表
     */
    List<Message> findList(@Param("userId") Integer userId,
                           @Param("title") String title,
                           @Param("status") Integer status);

    /**
     * 根据ID查询留言详情
     * @param id 留言ID
     * @return 留言信息
     */
    Message findById(@Param("id") Integer id);

    /**
     * 新增留言
     * @param message 留言信息
     * @return 影响行数
     */
    int insert(Message message);

    /**
     * 更新留言（回复）
     * @param message 留言信息
     * @return 影响行数
     */
    int update(Message message);

    /**
     * 删除留言
     * @param id 留言ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Integer id);
}
