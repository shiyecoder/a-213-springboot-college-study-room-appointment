package com.studyroom.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.studyroom.common.Constants;
import com.studyroom.common.PageResult;
import com.studyroom.entity.Reservation;
import com.studyroom.mapper.ReservationMapper;
import com.studyroom.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 预约服务实现类
 * 实现预约相关的业务逻辑
 */
@Service
public class ReservationServiceImpl implements ReservationService {

    @Autowired
    private ReservationMapper reservationMapper;

    /**
     * 分页查询预约列表
     */
    @Override
    public PageResult<Reservation> findList(Integer pageNum, Integer pageSize, Integer userId, Integer roomId, Integer status, String startDate, String endDate) {
        PageHelper.startPage(pageNum, pageSize);
        List<Reservation> list = reservationMapper.findList(userId, roomId, status, startDate, endDate);
        PageInfo<Reservation> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询预约详情
     */
    @Override
    public Reservation findById(Integer id) {
        return reservationMapper.findById(id);
    }

    /**
     * 创建预约
     * 需要检查座位在指定时间段是否已被预约
     */
    @Override
    public String add(Reservation reservation) {
        /* 检查座位时间冲突 */
        int conflict = reservationMapper.checkConflict(
                reservation.getSeatId(),
                reservation.getReserveDate().toString(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                null
        );
        if (conflict > 0) {
            return "该座位在选定时间段已被预约，请选择其他座位或时间";
        }
        /* 设置初始状态为待审核 */
        reservation.setStatus(Constants.RESERVATION_PENDING);
        reservationMapper.insert(reservation);
        return null;
    }

    /**
     * 更新预约
     * 检查新的时间段是否有冲突
     */
    @Override
    public String update(Reservation reservation) {
        /* 如果修改了座位或时间，需要检查冲突 */
        if (reservation.getSeatId() != null && reservation.getReserveDate() != null) {
            int conflict = reservationMapper.checkConflict(
                    reservation.getSeatId(),
                    reservation.getReserveDate().toString(),
                    reservation.getStartTime(),
                    reservation.getEndTime(),
                    reservation.getId()
            );
            if (conflict > 0) {
                return "该座位在选定时间段已被预约，请选择其他座位或时间";
            }
        }
        reservationMapper.update(reservation);
        return null;
    }

    /**
     * 审核预约（通过/拒绝）
     */
    @Override
    public String audit(Integer id, Integer status) {
        Reservation reservation = reservationMapper.findById(id);
        if (reservation == null) {
            return "预约不存在";
        }
        reservationMapper.updateStatus(id, status);
        return null;
    }

    /**
     * 取消预约
     */
    @Override
    public String cancel(Integer id) {
        Reservation reservation = reservationMapper.findById(id);
        if (reservation == null) {
            return "预约不存在";
        }
        reservationMapper.updateStatus(id, Constants.RESERVATION_CANCELLED);
        return null;
    }

    /**
     * 删除预约
     */
    @Override
    public String delete(Integer id) {
        reservationMapper.deleteById(id);
        return null;
    }
}
