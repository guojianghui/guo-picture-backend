package com.guojiang.guopicturebackend.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 通用删除请求类
 */
@Data
public class DeleteRequest implements Serializable {

    /**
     * 要删除的内容Id
     */
    private Long id;
    
    
}
