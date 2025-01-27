package com.guojiang.guopicturebackend.model.dto.picture;

import com.baomidou.mybatisplus.annotation.TableField;
import com.guojiang.guopicturebackend.api.aliyunai.model.CreateOutPaintingTaskRequest;
import lombok.Data;

import java.io.Serializable;

/**
 * AI 扩图请求体
 */
@Data
public class CreatePictureOutPaintingTaskRequest implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = 7492118198247155384L;

    /**
     * 图片 id
     */
    private Long pictureId;

    /**
     * 扩图参数
     */
    private CreateOutPaintingTaskRequest.Parameters parameters;
}
