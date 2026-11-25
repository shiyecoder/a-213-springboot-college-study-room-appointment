package com.studyroom.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.studyroom.common.PageResult;
import com.studyroom.entity.Complaint;
import com.studyroom.mapper.ComplaintMapper;
import com.studyroom.service.ComplaintService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 投诉服务实现类
 * 实现投诉相关的业务逻辑
 */
@Service
public class ComplaintServiceImpl implements ComplaintService {

    @Autowired
    private ComplaintMapper complaintMapper;

    /**
     * 分页查询投诉列表
     */
    @Override
    public PageResult<Complaint> findList(Integer pageNum, Integer pageSize, Integer userId, String title, Integer status, String targetType) {
        PageHelper.startPage(pageNum, pageSize);
        List<Complaint> list = complaintMapper.findList(userId, title, status, targetType);
        PageInfo<Complaint> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询投诉
     */
    @Override
    public Complaint findById(Integer id) {
        return complaintMapper.findById(id);
    }

    /**
     * 新增投诉
     */
    @Override
    public String add(Complaint complaint) {
        complaintMapper.insert(complaint);
        return null;
    }

    /**
     * 回复/处理投诉
     * 更新回复内容、回复人和回复时间，状态改为已处理
     */
    @Override
    public String reply(Integer id, String reply, Integer replyUserId) {
        Complaint complaint = complaintMapper.findById(id);
        if (complaint == null) {
            return "投诉不存在";
        }
        complaint.setReply(reply);
        complaint.setReplyUserId(replyUserId);
        complaint.setReplyTime(LocalDateTime.now());
        complaint.setStatus(2);
        complaintMapper.update(complaint);
        return null;
    }

    /**
     * 更新投诉状态
     */
    @Override
    public String updateStatus(Integer id, Integer status) {
        complaintMapper.updateStatus(id, status);
        return null;
    }

    /**
     * 删除投诉
     */
    @Override
    public String delete(Integer id) {
        complaintMapper.deleteById(id);
        return null;
    }
}
