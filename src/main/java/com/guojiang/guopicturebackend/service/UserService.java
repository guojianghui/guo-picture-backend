package com.guojiang.guopicturebackend.service;

import com.guojiang.guopicturebackend.model.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @author 过江辉
 * @description 针对表【user(用户表)】的数据库操作Service
 * @createDate 2025-01-05 22:47:11
 */
public interface UserService extends IService<User> {

    /**
     * 用户注册
     * @param userAccount
     * @param userPassword
     * @param checkPassword
     * @return
     */
    long userRegister(String userAccount, String userPassword, String checkPassword);

    /**
     * 获得加密密码
     * @param userPassword
     * @return
     */
    String getEncryptPassword(String userPassword);
}
