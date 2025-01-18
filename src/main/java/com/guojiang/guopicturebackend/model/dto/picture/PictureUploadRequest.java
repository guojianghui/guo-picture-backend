package com.guojiang.guopicturebackend.model.dto.picture;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 图片上传请求体
 */
@Data
public class PictureUploadRequest implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = -1870002699007791642L;
    
    /**
     * 图片 id（用于修改）
     */
    private Long id;

    /**
     * 图片文件地址
     */
    private String fileUrl;
    
    /**
     * 图片名称
     */
    private String picName;

    /**
     * 批量图片分类  
     */
    private String category;

    /**
     * 批量图片标签  
     */
    private List<String> tags;
}
