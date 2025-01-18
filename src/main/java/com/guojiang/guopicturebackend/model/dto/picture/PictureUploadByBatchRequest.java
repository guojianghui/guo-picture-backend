package com.guojiang.guopicturebackend.model.dto.picture;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 批量导入图片请求体
 */
@Data
public class PictureUploadByBatchRequest implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = -4209788401775752425L;

    /**
     * 搜索词
     */
    private String searchText;

    /**
     * 抓取数量
     */
    private Integer count = 10;

    /**
     * 图片名称前缀
     */
    private String namePrefix;

    /**
     * 批量图片分类  
     */
    private String category;

    /**
     * 批量图片标签  
     */
    private List<String> tags;
}
