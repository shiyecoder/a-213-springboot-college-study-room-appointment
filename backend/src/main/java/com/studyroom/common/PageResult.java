package com.studyroom.common;

import lombok.Data;
import java.util.List;

/**
 * 分页结果封装类
 * 用于统一返回分页查询的结果数据
 */
@Data
public class PageResult<T> {

    /** 总记录数 */
    private Long total;

    /** 当前页数据列表 */
    private List<T> list;

    /** 当前页码 */
    private Integer pageNum;

    /** 每页大小 */
    private Integer pageSize;

    /**
     * 构造分页结果
     * @param total 总记录数
     * @param list 当前页数据列表
     */
    public PageResult(Long total, List<T> list) {
        this.total = total;
        this.list = list;
    }

    /**
     * 构造分页结果（带页码信息）
     * @param total 总记录数
     * @param list 当前页数据列表
     * @param pageNum 当前页码
     * @param pageSize 每页大小
     */
    public PageResult(Long total, List<T> list, Integer pageNum, Integer pageSize) {
        this.total = total;
        this.list = list;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
    }
}
