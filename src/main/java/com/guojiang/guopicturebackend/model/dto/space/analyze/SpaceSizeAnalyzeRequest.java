package com.guojiang.guopicturebackend.model.dto.space.analyze;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 空间图片大小分析请求体
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SpaceSizeAnalyzeRequest extends SpaceAnalyzeRequest {

    @TableField(exist = false)
    private static final long serialVersionUID = 9000102712699838824L;
}
