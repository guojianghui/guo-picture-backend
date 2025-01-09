package com.guojiang.guopicturebackend.model.vo.picture;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 常见图片标签、分类列表视图
 */
@Data
public class PictureTagCategoryVO implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = 4846921383508887747L;
    
    /**
     * 常见标签列表
     */
    @TableField(exist = false)
    private List<String> tagList;

    /**
     * 常见分类列表
     */
    @TableField(exist = false)
    private List<String> categoryList;
}
