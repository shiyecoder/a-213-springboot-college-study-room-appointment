package com.studyroom.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.studyroom.common.PageResult;
import com.studyroom.entity.Carousel;
import com.studyroom.mapper.CarouselMapper;
import com.studyroom.service.CarouselService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 轮播图服务实现类
 */
@Service
public class CarouselServiceImpl implements CarouselService {

    @Autowired
    private CarouselMapper carouselMapper;

    @Override
    public PageResult<Carousel> findList(Integer pageNum, Integer pageSize, String title, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Carousel> list = carouselMapper.findList(title, status);
        PageInfo<Carousel> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    @Override
    public List<Carousel> findEnabled() {
        return carouselMapper.findEnabled();
    }

    @Override
    public Carousel findById(Integer id) {
        return carouselMapper.findById(id);
    }

    @Override
    public String add(Carousel carousel) {
        if (carousel.getImageUrl() == null || carousel.getImageUrl().isEmpty()) {
            return "图片不能为空";
        }
        carouselMapper.insert(carousel);
        return null;
    }

    @Override
    public String update(Carousel carousel) {
        carouselMapper.update(carousel);
        return null;
    }

    @Override
    public String delete(Integer id) {
        carouselMapper.deleteById(id);
        return null;
    }
}
