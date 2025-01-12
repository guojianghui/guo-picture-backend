package com.guojiang.guopicturebackend.model.vo.user;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 用户身份列表视图
 */
@Data
public class UserRoleVO implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = -6036652775302615264L;
    
    /**
     * 用户身份列表
     */
    @TableField(exist = false)
    private List<String> userRoleList;
}
