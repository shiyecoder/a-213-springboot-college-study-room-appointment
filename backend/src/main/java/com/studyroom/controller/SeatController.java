package com.studyroom.controller;

import com.studyroom.common.PageResult;
import com.studyroom.common.Result;
import com.studyroom.entity.Seat;
import com.studyroom.service.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 座位管理控制器
 * 处理座位的增删改查、查询可用座位等请求
 */
@RestController
@RequestMapping("/api/seat")
public class SeatController {

    @Autowired
    private SeatService seatService;

    /**
     * 分页查询座位列表
     * 支持按自习室ID、状态筛选
     */
    @GetMapping("/list")
    public Result<PageResult<Seat>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer roomId,
            @RequestParam(required = false) Integer status) {
        PageResult<Seat> pageResult = seatService.findList(pageNum, pageSize, roomId, status);
        return Result.success(pageResult);
    }

    /**
     * 查询可用座位
     * 返回指定自习室在指定日期和时间段内未被预约的座位
     * @param roomId 自习室ID
     * @param reserveDate 预约日期
     * @param startTime 开始时间
     * @param endTime 结束时间
     */
    @GetMapping("/available")
    public Result<List<Seat>> available(
            @RequestParam Integer roomId,
            @RequestParam String reserveDate,
            @RequestParam String startTime,
            @RequestParam String endTime) {
        List<Seat> list = seatService.findAvailable(roomId, reserveDate, startTime, endTime);
        return Result.success(list);
    }

    /**
     * 根据ID查询座位
     * @param id 座位ID
     */
    @GetMapping("/{id}")
    public Result<Seat> getById(@PathVariable Integer id) {
        Seat seat = seatService.findById(id);
        if (seat == null) {
            return Result.error("座位不存在");
        }
        return Result.success(seat);
    }

    /**
     * 新增座位
     * @param seat 座位信息
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody Seat seat) {
        String errorMsg = seatService.add(seat);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 更新座位
     * @param seat 座位信息
     */
    @PutMapping("/update")
    public Result<Void> update(@RequestBody Seat seat) {
        String errorMsg = seatService.update(seat);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 删除座位
     * @param id 座位ID
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        String errorMsg = seatService.delete(id);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }
}
