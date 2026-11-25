package com.studyroom.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.studyroom.common.PageResult;
import com.studyroom.entity.Seat;
import com.studyroom.mapper.SeatMapper;
import com.studyroom.service.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 座位服务实现类
 * 实现座位相关的业务逻辑
 */
@Service
public class SeatServiceImpl implements SeatService {

    @Autowired
    private SeatMapper seatMapper;

    /**
     * 分页查询座位列表
     */
    @Override
    public PageResult<Seat> findList(Integer pageNum, Integer pageSize, Integer roomId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Seat> list = seatMapper.findList(roomId, status);
        PageInfo<Seat> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 查询可用座位
     * 排除在指定日期和时间段内已被预约的座位
     */
    @Override
    public List<Seat> findAvailable(Integer roomId, String reserveDate, String startTime, String endTime) {
        return seatMapper.findAvailable(roomId, reserveDate, startTime, endTime);
    }

    /**
     * 根据ID查询座位
     */
    @Override
    public Seat findById(Integer id) {
        return seatMapper.findById(id);
    }

    /**
     * 新增座位
     */
    @Override
    public String add(Seat seat) {
        seatMapper.insert(seat);
        return null;
    }

    /**
     * 更新座位
     */
    @Override
    public String update(Seat seat) {
        seatMapper.update(seat);
        return null;
    }

    /**
     * 删除座位
     */
    @Override
    public String delete(Integer id) {
        seatMapper.deleteById(id);
        return null;
    }
}
