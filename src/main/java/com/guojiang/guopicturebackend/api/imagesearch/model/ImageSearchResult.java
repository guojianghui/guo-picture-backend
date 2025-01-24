package com.guojiang.guopicturebackend.api.imagesearch.model;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;

@Data
public class ImageSearchResult implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = -1863487098184227097L;
    
    /**
     * 缩略图地址
     */
    private String thumbUrl;

    /**
     * 来源地址
     */
    private String fromUrl;
}
