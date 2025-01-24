package com.guojiang.guopicturebackend.model.dto.picture;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;

/**
 * 主色调搜图请求体
 */
@Data
public class SearchPictureByColorRequest implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = 6575985158136678553L;

    /**
     * 图片主色调
     */
    private String picColor;

    /**
     * 空间 id
     */
    private Long spaceId;
}
