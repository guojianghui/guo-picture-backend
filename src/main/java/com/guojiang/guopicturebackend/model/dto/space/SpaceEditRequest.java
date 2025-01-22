package com.guojiang.guopicturebackend.model.dto.space;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;

/**
 * 空间编辑请求体
 */
@Data
public class SpaceEditRequest implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = -6125022130139214690L;
    
    /**
     * 空间 id
     */
    private Long id;

    /**
     * 空间名称
     */
    private String spaceName;

    /**
     * 空间级别：0-普通用户版 1-会员版 2-超级会员版
     */
    private Integer spaceLevel;
}
