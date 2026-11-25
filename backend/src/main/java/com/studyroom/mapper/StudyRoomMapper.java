package com.studyroom.mapper;

import com.studyroom.entity.StudyRoom;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 自习室数据访问接口
 * 提供自习室表(study_room)的增删改查操作
 */
@Mapper
public interface StudyRoomMapper {

    /**
     * 分页查询自习室列表（支持条件筛选）
     * @param roomName 自习室名称（模糊匹配）
     * @param building 教学楼（模糊匹配）
     * @param status 状态
     * @return 自习室列表
     */
    List<StudyRoom> findList(@Param("roomName") String roomName,
                             @Param("building") String building,
                             @Param("status") Integer status);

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
    StudyRoom findById(@Param("id") Integer id);

    /**
     * 新增自习室
     * @param room 自习室信息
     * @return 影响行数
     */
    int insert(StudyRoom room);

    /**
     * 更新自习室
     * @param room 自习室信息
     * @return 影响行数
     */
    int update(StudyRoom room);

    /**
     * 更新自习室状态
     * @param id 自习室ID
     * @param status 新状态
     * @return 影响行数
     */
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    /**
     * 删除自习室
     * @param id 自习室ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Integer id);

    /**
     * 统计自习室总数
     * @return 自习室总数
     */
    int countTotal();

    /**
     * 查询自习室使用率排名
     * @return 自习室名称和预约次数
     */
    List<Map<String, Object>> roomUsageRanking();
}
