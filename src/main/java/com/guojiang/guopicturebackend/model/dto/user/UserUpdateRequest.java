package com.guojiang.guopicturebackend.model.dto.user;


import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户更新请求体（管理员使用）
 */
@Data
public class UserUpdateRequest implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = -8792246021778697002L;
    
    /**
     * id
     */
    private Long id;
    
    /**
     * 用户昵称
     */
    private String userName;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 个性签名（用户简介）
     */
    private String userProfile;

    /**
     * 用户角色：user/admin
     */
    private String userRole;
}
