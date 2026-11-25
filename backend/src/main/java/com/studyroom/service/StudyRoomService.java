package com.studyroom.service;

import com.studyroom.common.PageResult;
import com.studyroom.entity.StudyRoom;

import java.util.List;

/**
 * 自习室服务接口
 * 定义自习室相关的业务逻辑方法
 */
public interface StudyRoomService {

    /**
     * 分页查询自习室列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param roomName 自习室名称
     * @param building 教学楼
     * @param status 状态
     * @return 分页结果
     */
    PageResult<StudyRoom> findList(Integer pageNum, Integer pageSize, String roomName, String building, Integer status);

    /**
     * 查询所有自习室（用于下拉选择）
     * @return 自习室列表
     */
    List<StudyRoom> findAll();

    /**
     * 根据ID查询自习室
     * @param id 自习室ID
     * @return 自习室信息
     */
    StudyRoom findById(Integer id);

    /**
     * 新增自习室
     * @param room 自习室信息
     * @return 操作结果消息
     */
    String add(StudyRoom room);

    /**
     * 更新自习室
     * @param room 自习室信息
     * @return 操作结果消息
     */
    String update(StudyRoom room);

    /**
     * 切换自习室状态
     * @param id 自习室ID
     * @return 操作结果消息
     */
    String toggleStatus(Integer id);

    /**
     * 删除自习室
     * @param id 自习室ID
     * @return 操作结果消息
     */
    String delete(Integer id);
}
