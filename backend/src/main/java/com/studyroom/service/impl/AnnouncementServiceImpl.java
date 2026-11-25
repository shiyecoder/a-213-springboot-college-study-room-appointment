package com.studyroom.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.studyroom.common.PageResult;
import com.studyroom.entity.Announcement;
import com.studyroom.mapper.AnnouncementMapper;
import com.studyroom.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 公告服务实现类
 * 实现公告相关的业务逻辑
 */
@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    @Autowired
    private AnnouncementMapper announcementMapper;

    /**
     * 分页查询公告列表
     */
    @Override
    public PageResult<Announcement> findList(Integer pageNum, Integer pageSize, String title, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Announcement> list = announcementMapper.findList(title, status);
        PageInfo<Announcement> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询公告
     */
    @Override
    public Announcement findById(Integer id) {
        return announcementMapper.findById(id);
    }

    /**
     * 新增公告
     */
    @Override
    public String add(Announcement announcement) {
        announcementMapper.insert(announcement);
        return null;
    }

    /**
     * 更新公告
     */
    @Override
    public String update(Announcement announcement) {
        announcementMapper.update(announcement);
        return null;
    }

    /**
     * 删除公告
     */
    @Override
    public String delete(Integer id) {
        announcementMapper.deleteById(id);
        return null;
    }
}
