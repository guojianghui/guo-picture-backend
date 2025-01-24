package com.guojiang.guopicturebackend.model.vo.picture;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 图片格式列表视图
 */
@Data
public class PictureFormatVO implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = -3696908785595446194L;

    /**
     * 图片格式列表
     */
    @TableField(exist = false)
    private List<String> formatList;
}
