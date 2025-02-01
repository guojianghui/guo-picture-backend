package com.guojiang.guopicturebackend.manager.auth.model;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 空间成员权限角色配置
 */
@Data
public class SpaceUserAuthConfig implements Serializable {
    
    @TableField(exist = false)
    private static final long serialVersionUID = -479575622722346946L;

    /**
     * 权限列表
     */
    private List<SpaceUserPermission> permissions;

    /**
     * 角色列表
     */
    private List<SpaceUserRole> roles;
}
