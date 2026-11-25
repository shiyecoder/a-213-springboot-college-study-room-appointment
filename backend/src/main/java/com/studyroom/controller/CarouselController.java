package com.studyroom.controller;

import com.studyroom.common.PageResult;
import com.studyroom.common.Result;
import com.studyroom.entity.Carousel;
import com.studyroom.service.CarouselService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 轮播图管理控制器
 * 处理轮播图的增删改查
 */
@RestController
@RequestMapping("/api/carousel")
public class CarouselController {

    @Autowired
    private CarouselService carouselService;

    /**
     * 分页查询轮播图列表（管理端）
     */
    @GetMapping("/list")
    public Result<PageResult<Carousel>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status) {
        PageResult<Carousel> pageResult = carouselService.findList(pageNum, pageSize, title, status);
        return Result.success(pageResult);
    }

    /**
     * 获取启用的轮播图列表（用户端首页）
     */
    @GetMapping("/enabled")
    public Result<List<Carousel>> getEnabled() {
        List<Carousel> list = carouselService.findEnabled();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Carousel> getById(@PathVariable Integer id) {
        Carousel carousel = carouselService.findById(id);
        if (carousel == null) {
            return Result.error("轮播图不存在");
        }
        return Result.success(carousel);
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Carousel carousel) {
        String errorMsg = carouselService.add(carousel);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody Carousel carousel) {
        String errorMsg = carouselService.update(carousel);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        String errorMsg = carouselService.delete(id);
        if (errorMsg != null) {
            return Result.error(errorMsg);
        }
        return Result.success();
    }
}
