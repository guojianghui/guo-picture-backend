package com.guojiang.guopicturebackend.model.dto.picture;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 图片更新请求体（管理员使用）
 */
@Data  
public class PictureUpdateRequest implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = -8647433761734275807L;
  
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
     * 图片主色调
     */
    private String picColor;
  
    /**  
     * 分类  
     */  
    private String category;  
  
    /**  
     * 标签  
     */  
    private List<String> tags;
}
