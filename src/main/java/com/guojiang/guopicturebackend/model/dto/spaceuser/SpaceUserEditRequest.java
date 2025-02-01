package com.guojiang.guopicturebackend.model.dto.spaceuser;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;

@Data
public class SpaceUserEditRequest implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = 1916860574528465547L;

    /**
     * id
     */
    private Long id;

    /**
     * 空间角色：viewer/editor/admin
     */
    private String spaceRole;
}
