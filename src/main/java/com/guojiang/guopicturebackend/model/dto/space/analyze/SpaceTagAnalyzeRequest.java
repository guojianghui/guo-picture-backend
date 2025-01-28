package com.guojiang.guopicturebackend.model.dto.space.analyze;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 空间内标签分析请求体
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SpaceTagAnalyzeRequest extends SpaceAnalyzeRequest {

    @TableField(exist = false)
    private static final long serialVersionUID = 3399522685232557434L;
}
