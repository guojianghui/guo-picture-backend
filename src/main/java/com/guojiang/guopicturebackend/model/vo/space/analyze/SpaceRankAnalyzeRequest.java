package com.guojiang.guopicturebackend.model.vo.space.analyze;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;

/**
 * 空间使用排行分析请求体（默认取前十，仅管理员可用）
 */
@Data
public class SpaceRankAnalyzeRequest implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = 4310231912802278519L;

    /**
     * 排名前 N 的空间
     */
    private Integer topN = 10;
}
