package com.studyroom.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.studyroom.common.Constants;
import com.studyroom.common.PageResult;
import com.studyroom.entity.CheckIn;
import com.studyroom.entity.Reservation;
import com.studyroom.mapper.CheckInMapper;
import com.studyroom.mapper.ReservationMapper;
import com.studyroom.service.CheckInService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 签到服务实现类
 * 实现签到相关的业务逻辑
 */
@Service
public class CheckInServiceImpl implements CheckInService {

    @Autowired
    private CheckInMapper checkInMapper;

    @Autowired
    private ReservationMapper reservationMapper;

    /**
     * 分页查询签到列表
     */
    @Override
    public PageResult<CheckIn> findList(Integer pageNum, Integer pageSize, Integer userId, Integer status, String startDate, String endDate) {
        PageHelper.startPage(pageNum, pageSize);
        List<CheckIn> list = checkInMapper.findList(userId, status, startDate, endDate);
        PageInfo<CheckIn> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询签到
     */
    @Override
    public CheckIn findById(Integer id) {
        return checkInMapper.findById(id);
    }

    /**
     * 签到操作
     * 需要检查预约状态是否为已通过，且未签到过
     */
    @Override
    @Transactional
    public String checkIn(Integer reservationId, Integer userId) {
        /* 查询预约信息 */
        Reservation reservation = reservationMapper.findById(reservationId);
        if (reservation == null) {
            return "预约不存在";
        }
        /* 检查预约状态是否为已通过 */
        if (!Constants.RESERVATION_APPROVED.equals(reservation.getStatus())) {
            return "该预约未通过审核，无法签到";
        }
        /* 检查是否已签到 */
        CheckIn existCheckIn = checkInMapper.findByReservationId(reservationId);
        if (existCheckIn != null) {
            return "该预约已签到，请勿重复签到";
        }
        /* 创建签到记录 */
        CheckIn checkIn = new CheckIn();
        checkIn.setReservationId(reservationId);
        checkIn.setUserId(userId);
        checkIn.setCheckInTime(LocalDateTime.now());
        checkIn.setStatus(Constants.CHECKIN_STATUS_IN);
        checkInMapper.insert(checkIn);
        return null;
    }

    /**
     * 签退操作
     * 更新签到记录的签退时间和状态，并将预约标记为已完成
     */
    @Override
    @Transactional
    public String checkOut(Integer reservationId, Integer userId) {
        /* 查询签到记录 */
        CheckIn checkIn = checkInMapper.findByReservationId(reservationId);
        if (checkIn == null) {
            return "未找到签到记录，请先签到";
        }
        if (Constants.CHECKIN_STATUS_OUT.equals(checkIn.getStatus())) {
            return "已签退，请勿重复操作";
        }
        /* 更新签退时间和状态 */
        checkIn.setCheckOutTime(LocalDateTime.now());
        checkIn.setStatus(Constants.CHECKIN_STATUS_OUT);
        checkInMapper.update(checkIn);
        /* 将对应预约状态更新为已完成 */
        reservationMapper.updateStatus(reservationId, Constants.RESERVATION_COMPLETED);
        return null;
    }

    /**
     * 更新签到状态（如标记缺勤等）
     */
    @Override
    public String updateStatus(Integer id, Integer status) {
        checkInMapper.updateStatus(id, status);
        return null;
    }
}
