package com.studyroom.service;

import com.studyroom.common.PageResult;
import com.studyroom.entity.Carousel;

import java.util.List;

/**
 * 轮播图服务接口
 */
public interface CarouselService {

    PageResult<Carousel> findList(Integer pageNum, Integer pageSize, String title, Integer status);

    List<Carousel> findEnabled();

    Carousel findById(Integer id);

    String add(Carousel carousel);

    String update(Carousel carousel);

    String delete(Integer id);
}
