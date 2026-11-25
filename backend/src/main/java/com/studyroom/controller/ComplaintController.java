package com.studyroom.controller;

import com.studyroom.common.Constants;
import com.studyroom.common.PageResult;
import com.studyroom.common.Result;
import com.studyroom.entity.Complaint;
import com.studyroom.service.ComplaintService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 投诉管理控制器
 * 处理投诉的增删改查、回复/处理、状态更新等请求
 */
@RestController
@RequestMapping("/api/complaint")
public class ComplaintController {

    @Autowired
    private ComplaintService complaintService;

    /**
     * 分页查询投诉列表
     * 管理员查看所有，普通用户只能查看自己的
     * 支持按标题、状态、目标类型筛选
     */
    @GetMapping("/list")
    public Result<PageResult<Complaint>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String targetType,
            HttpSession session) {
        /* 获取当前用户角色，如果不是管理员/工作人员，只能查看自己的投诉 */
        Integer roleId = (Integer) session.getAttribute(Constants.SESSION_ROLE_ID);
        if (!Constants.ROLE_ADMIN.equals(roleId) && !Constants.ROLE_STAFF.equals(roleId)) {
            userId = (Integer) session.getAttribute(Constants.SESSION_USER_ID);
        }
        PageResult<Complaint> pageResult = complaintService.findList(pageNum, pageSize, userId, title, status, targetType);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询投诉
     * @param id 投诉ID
     */
    @GetMapping("/{id}")
    public Result<Complaint> getById(@PathVariable Integer id) {
        Complaint complaint = complaintService.findById(id);
        if (complaint == null) {
            return Result.error("投诉不存在");
        }
        return Result.success(complaint);
    }

    /**
     * 提交投诉
     * 自动设置当前登录用户为投诉人
     * @param complaint 投诉信息
     * @param session HTTP会话
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody Complaint complaint, HttpSession session) {
        Integer userId = (Integer) session.getAttribute(Constants.SESSION_USER_ID);
        complaint.setUserId(userId);
        String errorMsg = complaintService.add(complaint);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 回复/处理投诉
     * @param id 投诉ID
     * @param params 包含reply字段
     * @param session HTTP会话
     */
    @PutMapping("/reply/{id}")
    public Result<Void> reply(@PathVariable Integer id, @RequestBody Map<String, String> params, HttpSession session) {
        Integer replyUserId = (Integer) session.getAttribute(Constants.SESSION_USER_ID);
        String reply = params.get("reply");
        String errorMsg = complaintService.reply(id, reply, replyUserId);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 更新投诉状态
     * @param id 投诉ID
     * @param params 包含status字段
     */
    @PutMapping("/status/{id}")
    public Result<Void> updateStatus(@PathVariable Integer id, @RequestBody Map<String, Integer> params) {
        Integer status = params.get("status");
        String errorMsg = complaintService.updateStatus(id, status);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 删除投诉
     * @param id 投诉ID
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        String errorMsg = complaintService.delete(id);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }
}
