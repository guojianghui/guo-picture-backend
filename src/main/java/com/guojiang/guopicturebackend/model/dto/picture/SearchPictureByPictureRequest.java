package com.guojiang.guopicturebackend.model.dto.picture;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;

/**
 * 果酱识图请求体
 */
@Data
public class SearchPictureByPictureRequest implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = -1255932631101524144L;

    /**
     * 图片 id
     */
    private Long pictureId;
}
