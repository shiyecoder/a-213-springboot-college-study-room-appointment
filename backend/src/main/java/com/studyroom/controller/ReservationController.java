package com.studyroom.controller;

import com.studyroom.common.Constants;
import com.studyroom.common.PageResult;
import com.studyroom.common.Result;
import com.studyroom.entity.Reservation;
import com.studyroom.service.ReservationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 预约管理控制器
 * 处理预约的增删改查、审核、取消等请求
 */
@RestController
@RequestMapping("/api/reservation")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    /**
     * 分页查询预约列表
     * 管理员/工作人员可查看所有预约，普通用户只能查看自己的
     * 支持按用户ID、自习室ID、状态、日期范围筛选
     */
    @GetMapping("/list")
    public Result<PageResult<Reservation>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) Integer roomId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpSession session) {
        Integer roleId = (Integer) session.getAttribute(Constants.SESSION_ROLE_ID);
        if (!Constants.ROLE_ADMIN.equals(roleId) && !Constants.ROLE_STAFF.equals(roleId)) {
            userId = (Integer) session.getAttribute(Constants.SESSION_USER_ID);
        }
        PageResult<Reservation> pageResult = reservationService.findList(pageNum, pageSize, userId, roomId, status, startDate, endDate);
        return Result.success(pageResult);
    }

    /**
     * 查询当前用户的预约列表
     * @param session HTTP会话
     */
    @GetMapping("/mine")
    public Result<PageResult<Reservation>> mine(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer roomId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpSession session) {
        Integer userId = (Integer) session.getAttribute(Constants.SESSION_USER_ID);
        PageResult<Reservation> pageResult = reservationService.findList(pageNum, pageSize, userId, roomId, status, startDate, endDate);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询预约详情
     * @param id 预约ID
     */
    @GetMapping("/{id}")
    public Result<Reservation> getById(@PathVariable Integer id) {
        Reservation reservation = reservationService.findById(id);
        if (reservation == null) {
            return Result.error("预约不存在");
        }
        return Result.success(reservation);
    }

    /**
     * 创建预约
     * 自动设置当前登录用户为预约人
     * @param reservation 预约信息
     * @param session HTTP会话
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody Reservation reservation, HttpSession session) {
        Integer userId = (Integer) session.getAttribute(Constants.SESSION_USER_ID);
        reservation.setUserId(userId);
        String errorMsg = reservationService.add(reservation);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 更新预约
     * @param reservation 预约信息
     */
    @PutMapping("/update")
    public Result<Void> update(@RequestBody Reservation reservation) {
        String errorMsg = reservationService.update(reservation);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 审核预约（通过/拒绝）
     * @param id 预约ID
     * @param params 包含status字段
     */
    @PutMapping("/audit/{id}")
    public Result<Void> audit(@PathVariable Integer id, @RequestBody Map<String, Integer> params) {
        Integer status = params.get("status");
        String errorMsg = reservationService.audit(id, status);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 取消预约
     * @param id 预约ID
     */
    @PutMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Integer id) {
        String errorMsg = reservationService.cancel(id);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 删除预约
     * @param id 预约ID
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        String errorMsg = reservationService.delete(id);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }
}
