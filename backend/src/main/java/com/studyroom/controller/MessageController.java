package com.studyroom.controller;

import com.studyroom.common.Constants;
import com.studyroom.common.PageResult;
import com.studyroom.common.Result;
import com.studyroom.entity.Message;
import com.studyroom.service.MessageService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 留言管理控制器
 * 处理留言的增删改查、回复等请求
 */
@RestController
@RequestMapping("/api/message")
public class MessageController {

    @Autowired
    private MessageService messageService;

    /**
     * 分页查询留言列表
     * 管理员查看所有，普通用户只能查看自己的
     * 支持按标题、状态筛选
     */
    @GetMapping("/list")
    public Result<PageResult<Message>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status,
            HttpSession session) {
        /* 获取当前用户角色，如果不是管理员/工作人员，只能查看自己的留言 */
        Integer roleId = (Integer) session.getAttribute(Constants.SESSION_ROLE_ID);
        if (!Constants.ROLE_ADMIN.equals(roleId) && !Constants.ROLE_STAFF.equals(roleId)) {
            userId = (Integer) session.getAttribute(Constants.SESSION_USER_ID);
        }
        PageResult<Message> pageResult = messageService.findList(pageNum, pageSize, userId, title, status);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询留言
     * @param id 留言ID
     */
    @GetMapping("/{id}")
    public Result<Message> getById(@PathVariable Integer id) {
        Message message = messageService.findById(id);
        if (message == null) {
            return Result.error("留言不存在");
        }
        return Result.success(message);
    }

    /**
     * 提交留言
     * 自动设置当前登录用户为留言人
     * @param message 留言信息
     * @param session HTTP会话
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody Message message, HttpSession session) {
        Integer userId = (Integer) session.getAttribute(Constants.SESSION_USER_ID);
        message.setUserId(userId);
        String errorMsg = messageService.add(message);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 回复留言
     * @param id 留言ID
     * @param params 包含reply字段
     * @param session HTTP会话
     */
    @PutMapping("/reply/{id}")
    public Result<Void> reply(@PathVariable Integer id, @RequestBody Map<String, String> params, HttpSession session) {
        Integer replyUserId = (Integer) session.getAttribute(Constants.SESSION_USER_ID);
        String reply = params.get("reply");
        String errorMsg = messageService.reply(id, reply, replyUserId);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 删除留言
     * @param id 留言ID
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        String errorMsg = messageService.delete(id);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }
}
