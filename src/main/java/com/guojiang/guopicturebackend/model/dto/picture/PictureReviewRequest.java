package com.guojiang.guopicturebackend.model.dto.picture;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 图片审核请求体（管理员使用）
 */
@Data  
public class PictureReviewRequest implements Serializable {
    
    @TableField(exist = false)
    private static final long serialVersionUID = 9114820297166852115L;
    
    /**  
     * id  
     */  
    private Long id;

    /**
     * 审核状态：0-待审核; 1-通过; 2-拒绝
     */
    private Integer reviewStatus;

    /**
     * 审核信息
     */
    private String reviewMessage;
}
