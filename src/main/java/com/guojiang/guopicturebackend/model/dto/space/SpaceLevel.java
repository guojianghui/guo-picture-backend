package com.guojiang.guopicturebackend.model.dto.space;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

/**
 * 空间级别
 */
@Data
@AllArgsConstructor
public class SpaceLevel implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = -3185274664599454780L;

    /**
     * 值
     */
    private int value;

    /**
     * 级别名称
     */
    private String text;

    /**
     * 最大图片数量
     */
    private long maxCount;

    /**
     * 空间最大容量
     */
    private long maxSize;
}
