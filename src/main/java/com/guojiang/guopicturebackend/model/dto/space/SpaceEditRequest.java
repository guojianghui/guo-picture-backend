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
    private static final long serialVersionUID = -551391861017482744L;
    
    /**
     * 空间 id
     */
    private Long id;

    /**
     * 空间名称
     */
    private String spaceName;
}
