package com.studyroom.controller;

import com.studyroom.common.PageResult;
import com.studyroom.common.Result;
import com.studyroom.entity.StudyRoom;
import com.studyroom.service.StudyRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 自习室管理控制器
 * 处理自习室的增删改查、状态管理等请求
 */
@RestController
@RequestMapping("/api/studyroom")
public class StudyRoomController {

    @Autowired
    private StudyRoomService studyRoomService;

    /**
     * 分页查询自习室列表
     * 支持按名称、教学楼、状态筛选
     */
    @GetMapping("/list")
    public Result<PageResult<StudyRoom>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String roomName,
            @RequestParam(required = false) String building,
            @RequestParam(required = false) Integer status) {
        PageResult<StudyRoom> pageResult = studyRoomService.findList(pageNum, pageSize, roomName, building, status);
        return Result.success(pageResult);
    }

    /**
     * 查询所有自习室（用于下拉选择）
     */
    @GetMapping("/all")
    public Result<List<StudyRoom>> all() {
        List<StudyRoom> list = studyRoomService.findAll();
        return Result.success(list);
    }

    /**
     * 根据ID查询自习室
     * @param id 自习室ID
     */
    @GetMapping("/{id}")
    public Result<StudyRoom> getById(@PathVariable Integer id) {
        StudyRoom room = studyRoomService.findById(id);
        if (room == null) {
            return Result.error("自习室不存在");
        }
        return Result.success(room);
    }

    /**
     * 新增自习室
     * @param room 自习室信息（可包含图片路径）
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody StudyRoom room) {
        String errorMsg = studyRoomService.add(room);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 更新自习室
     * @param room 自习室信息
     */
    @PutMapping("/update")
    public Result<Void> update(@RequestBody StudyRoom room) {
        String errorMsg = studyRoomService.update(room);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 切换自习室状态（开放/关闭）
     * @param id 自习室ID
     */
    @PutMapping("/status/{id}")
    public Result<Void> toggleStatus(@PathVariable Integer id) {
        String errorMsg = studyRoomService.toggleStatus(id);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 删除自习室
     * @param id 自习室ID
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        String errorMsg = studyRoomService.delete(id);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }
}
