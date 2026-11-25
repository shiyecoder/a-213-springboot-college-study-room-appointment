package com.studyroom.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.studyroom.common.PageResult;
import com.studyroom.entity.StudyRoom;
import com.studyroom.mapper.StudyRoomMapper;
import com.studyroom.service.StudyRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 自习室服务实现类
 * 实现自习室相关的业务逻辑
 */
@Service
public class StudyRoomServiceImpl implements StudyRoomService {

    @Autowired
    private StudyRoomMapper studyRoomMapper;

    /**
     * 分页查询自习室列表
     */
    @Override
    public PageResult<StudyRoom> findList(Integer pageNum, Integer pageSize, String roomName, String building, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<StudyRoom> list = studyRoomMapper.findList(roomName, building, status);
        PageInfo<StudyRoom> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 查询所有自习室（用于下拉选择）
     */
    @Override
    public List<StudyRoom> findAll() {
        return studyRoomMapper.findAll();
    }

    /**
     * 根据ID查询自习室
     */
    @Override
    public StudyRoom findById(Integer id) {
        return studyRoomMapper.findById(id);
    }

    /**
     * 新增自习室
     */
    @Override
    public String add(StudyRoom room) {
        studyRoomMapper.insert(room);
        return null;
    }

    /**
     * 更新自习室
     */
    @Override
    public String update(StudyRoom room) {
        studyRoomMapper.update(room);
        return null;
    }

    /**
     * 切换自习室状态（开放/关闭）
     */
    @Override
    public String toggleStatus(Integer id) {
        StudyRoom room = studyRoomMapper.findById(id);
        if (room == null) {
            return "自习室不存在";
        }
        Integer newStatus = room.getStatus() == 1 ? 0 : 1;
        studyRoomMapper.updateStatus(id, newStatus);
        return null;
    }

    /**
     * 删除自习室
     */
    @Override
    public String delete(Integer id) {
        studyRoomMapper.deleteById(id);
        return null;
    }
}
