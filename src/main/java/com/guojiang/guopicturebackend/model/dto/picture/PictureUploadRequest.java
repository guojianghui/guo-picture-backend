package com.guojiang.guopicturebackend.model.dto.picture;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import java.io.Serializable;

/**
 * 图片上传请求体
 */
@Data
public class PictureUploadRequest implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = 4704831434608948331L;
    
    /**
     * 图片 id（用于修改）
     */
    private Long id;

    /**
     * 图片文件地址
     */
    private String fileUrl;
}
