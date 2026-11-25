package com.studyroom.mapper;

import com.studyroom.entity.Complaint;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 投诉数据访问接口
 * 提供投诉表(complaint)的增删改查操作
 */
@Mapper
public interface ComplaintMapper {

    /**
     * 分页查询投诉列表（支持条件筛选，关联用户名和回复人姓名）
     * @param userId 用户ID（为空则查所有）
     * @param title 标题（模糊匹配）
     * @param status 状态
     * @param targetType 目标类型
     * @return 投诉列表
     */
    List<Complaint> findList(@Param("userId") Integer userId,
                             @Param("title") String title,
                             @Param("status") Integer status,
                             @Param("targetType") String targetType);

    /**
     * 根据ID查询投诉详情
     * @param id 投诉ID
     * @return 投诉信息
     */
    Complaint findById(@Param("id") Integer id);

    /**
     * 新增投诉
     * @param complaint 投诉信息
     * @return 影响行数
     */
    int insert(Complaint complaint);

    /**
     * 更新投诉
     * @param complaint 投诉信息
     * @return 影响行数
     */
    int update(Complaint complaint);

    /**
     * 更新投诉状态
     * @param id 投诉ID
     * @param status 新状态
     * @return 影响行数
     */
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    /**
     * 删除投诉
     * @param id 投诉ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Integer id);
}
