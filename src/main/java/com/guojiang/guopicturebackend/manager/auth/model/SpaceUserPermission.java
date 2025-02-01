package com.guojiang.guopicturebackend.manager.auth.model;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;

/**
 * 空间成员权限
 */
@Data
public class SpaceUserPermission implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = -4216000419794503365L;

    /**
     * 权限键
     */
    private String key;

    /**
     * 权限名称
     */
    private String name;

    /**
     * 权限描述
     */
    private String description;
}
