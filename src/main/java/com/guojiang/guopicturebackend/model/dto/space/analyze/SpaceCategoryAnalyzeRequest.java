package com.guojiang.guopicturebackend.model.dto.space.analyze;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 空间内图片分类分析请求体
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SpaceCategoryAnalyzeRequest extends SpaceAnalyzeRequest {

    @TableField(exist = false)
    private static final long serialVersionUID = -5625169179784239812L;
}
