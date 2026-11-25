package com.studyroom.controller;

import com.studyroom.common.Constants;
import com.studyroom.common.PageResult;
import com.studyroom.common.Result;
import com.studyroom.entity.Announcement;
import com.studyroom.service.AnnouncementService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 公告管理控制器
 * 处理公告的增删改查等请求
 */
@RestController
@RequestMapping("/api/announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    /**
     * 分页查询公告列表
     * 支持按标题、状态筛选
     */
    @GetMapping("/list")
    public Result<PageResult<Announcement>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status,
            HttpSession session) {
        Integer roleId = (Integer) session.getAttribute(Constants.SESSION_ROLE_ID);
        if (!Constants.ROLE_ADMIN.equals(roleId) && !Constants.ROLE_STAFF.equals(roleId)) {
            status = 1;
        }
        PageResult<Announcement> pageResult = announcementService.findList(pageNum, pageSize, title, status);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询公告
     * @param id 公告ID
     */
    @GetMapping("/{id}")
    public Result<Announcement> getById(@PathVariable Integer id) {
        Announcement announcement = announcementService.findById(id);
        if (announcement == null) {
            return Result.error("公告不存在");
        }
        return Result.success(announcement);
    }

    /**
     * 新增公告
     * 自动设置当前登录用户为发布人
     * @param announcement 公告信息
     * @param session HTTP会话
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody Announcement announcement, HttpSession session) {
        Integer userId = (Integer) session.getAttribute(Constants.SESSION_USER_ID);
        announcement.setPublisherId(userId);
        String errorMsg = announcementService.add(announcement);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 更新公告
     * @param announcement 公告信息
     */
    @PutMapping("/update")
    public Result<Void> update(@RequestBody Announcement announcement) {
        String errorMsg = announcementService.update(announcement);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    /**
     * 删除公告
     * @param id 公告ID
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        String errorMsg = announcementService.delete(id);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }
}
