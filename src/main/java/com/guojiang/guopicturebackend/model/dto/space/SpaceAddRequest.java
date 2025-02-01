package com.guojiang.guopicturebackend.model.dto.space;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;

/**
 * 空间创建请求体
 */
@Data
public class SpaceAddRequest implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = 5606095536872661928L;

    /**
     * 空间名称
     */
    private String spaceName;

    /**
     * 空间级别：0-普通用户版 1-会员版 2-超级会员版
     */
    private Integer spaceLevel;

    /**
     * 空间类型：0-私有 1-团队
     */
    private Integer spaceType;
}
