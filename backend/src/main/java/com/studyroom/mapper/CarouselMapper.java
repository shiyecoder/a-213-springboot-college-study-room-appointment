package com.studyroom.mapper;

import com.studyroom.entity.Carousel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 轮播图数据访问接口
 * 提供轮播图表(carousel)的增删改查操作
 */
@Mapper
public interface CarouselMapper {

    List<Carousel> findList(@Param("title") String title,
                            @Param("status") Integer status);

    List<Carousel> findEnabled();

    Carousel findById(@Param("id") Integer id);

    int insert(Carousel carousel);

    int update(Carousel carousel);

    int deleteById(@Param("id") Integer id);
}
