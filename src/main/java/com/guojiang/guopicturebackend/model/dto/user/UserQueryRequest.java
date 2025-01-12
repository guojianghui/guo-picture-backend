package com.guojiang.guopicturebackend.model.dto.user;

import com.baomidou.mybatisplus.annotation.TableField;
import com.guojiang.guopicturebackend.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;

/**
 * 用户查询请求体
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserQueryRequest extends PageRequest implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = 4363736304793265727L;
    
    /**
     * id
     */
    private Long id;

    /**
     * 用户昵称
     */
    private String userName;
    
    /**
     * 账号
     */
    private String userAccount;

    /**
     * 个性签名（用户简介）
     */
    private String userProfile;

    /**
     * 搜索词（同时搜昵称、个签等）
     */
    private String searchText;
    
    /**
     * 用户角色：user/admin
     */
    private String userRole;
}