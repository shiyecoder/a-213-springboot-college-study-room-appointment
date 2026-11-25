package com.studyroom.controller;

import com.studyroom.common.Constants;
import com.studyroom.common.PageResult;
import com.studyroom.common.Result;
import com.studyroom.entity.CheckIn;
import com.studyroom.service.CheckInService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 签到管理控制器
 * 处理签到、签退、查询签到记录等请求
 */
@RestController
@RequestMapping("/api/checkin")
public class CheckInController {

    @Autowired
    private CheckInService checkInService;

    /**
     * 分页查询签到列表
     * 支持按用户ID、状态、日期范围筛选
     */
    @GetMapping("/list")
    public Result<PageResult<CheckIn>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpSession session) {
        Integer roleId = (Integer) session.getAttribute(Constants.SESSION_ROLE_ID);
        if (!Constants.ROLE_ADMIN.equals(roleId) && !Constants.ROLE_STAFF.equals(roleId)) {
            userId = (Integer) session.getAttribute(Constants.SESSION_USER_ID);
        }
        PageResult<CheckIn> pageResult = checkInService.findList(pageNum, pageSize, userId, status, startDate, endDate);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询签到详情
     * @param id 签到ID
     */
    @GetMapping("/{id}")
    public Result<CheckIn> getById(@PathVariable Integer id) {
        CheckIn checkIn = checkInService.findById(id);
        if (checkIn == null) {
            return Result.error("签到记录不存在");
        }
        return Result.success(checkIn);
    }

    /**
     * 签到操作
     * 根据预约ID创建签到记录
     * @param reservationId 预约ID
     * @param session HTTP会话
     */
    @PostMapping("/checkin/{reservationId}")
    public Result<Void> checkIn(@PathVariable Integer reservationId, HttpSession session) {
        Integer userId = (Integer) session.getAttribute(Constants.SESSION_USER_ID);
        String errorMsg = checkInService.checkIn(reservationId, userId);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success("签到成功", null);
    }

    /**
     * 签退操作
     * 根据预约ID更新签到记录
     * @param reservationId 预约ID
     * @param session HTTP会话
     */
    @PostMapping("/checkout/{reservationId}")
    public Result<Void> checkOut(@PathVariable Integer reservationId, HttpSession session) {
        Integer userId = (Integer) session.getAttribute(Constants.SESSION_USER_ID);
        String errorMsg = checkInService.checkOut(reservationId, userId);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success("签退成功", null);
    }

    /**
     * 更新签到状态（如标记缺勤等）
     * @param id 签到ID
     * @param params 包含status字段
     */
    @PutMapping("/status/{id}")
    public Result<Void> updateStatus(@PathVariable Integer id, @RequestBody Map<String, Integer> params) {
        Integer status = params.get("status");
        String errorMsg = checkInService.updateStatus(id, status);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }
}
