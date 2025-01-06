package com.guojiang.guopicturebackend.model.dto.user;


import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import java.io.Serializable;

/**
 * 用户创建请求体（管理员使用）
 */
@Data
public class UserAddRequest implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = -6988704745392872991L;
    
    /**
     * 用户昵称
     */
    private String userName;
    
    /**
     * 账号
     */
    private String userAccount;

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
