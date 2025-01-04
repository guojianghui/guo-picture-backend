package com.guojiang.guopicturebackend.common;

import lombok.Data;

/**
 * 通用分页请求类
 */
@Data
public class PageRequest {

    /**
     * 当前页号（默认第一页）
     */
    private int current = 1;
    
    /**
     * 页面大小（默认一页十条）
     */
    private int pageSize = 10;

    /**
     * 排序字段
     */
    private String sortFiled;

    /**
     * 排列顺序（默认升序）
     */
    private String sortOrder = "descend";
}
