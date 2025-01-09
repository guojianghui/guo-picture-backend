package com.guojiang.guopicturebackend.model.dto.picture;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 图片编辑请求体（用户使用）
 */
@Data  
public class PictureEditRequest implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = 8913074515106577548L;

    /**  
     * id  
     */  
    private Long id;  
  
    /**  
     * 图片名称  
     */  
    private String name;  
  
    /**  
     * 简介  
     */  
    private String introduction;  
  
    /**  
     * 分类  
     */  
    private String category;  
  
    /**  
     * 标签  
     */  
    private List<String> tags;
}
