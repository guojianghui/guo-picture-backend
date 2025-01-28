package com.guojiang.guopicturebackend.model.dto.space.analyze;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 空间资源使用情况分析请求体
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SpaceUsageAnalyzeRequest extends SpaceAnalyzeRequest {
    
    @TableField(exist = false)
    private static final long serialVersionUID = -4745363646088383681L;
}
