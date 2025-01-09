package com.guojiang.guopicturebackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.guojiang.guopicturebackend.model.dto.user.UserQueryRequest;
import com.guojiang.guopicturebackend.model.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.guojiang.guopicturebackend.model.vo.user.LoginMaskedUserVO;
import com.guojiang.guopicturebackend.model.vo.user.MaskedUserVO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @author 过江辉
 * @description 针对表【user(用户表)】的数据库操作Service
 * @createDate 2025-01-05 22:47:11
 */
public interface UserService extends IService<User> {

    /**
     * 用户注册
     *
     * @param userAccount
     * @param userPassword
     * @param checkPassword
     * @return
     */
    long userRegister(String userAccount, String userPassword, String checkPassword);

    /**
     * 获得加密密码
     *
     * @param userPassword
     * @return 加密后的密码
     */
    String getEncryptPassword(String userPassword);


    /**
     * 用户登录
     *
     * @param userAccount
     * @param userPassword
     * @param request
     * @return 脱敏后的用户信息
     */
    LoginMaskedUserVO userLogin(String userAccount, String userPassword, HttpServletRequest request);

    /**
     * 获取当前登录用户脱敏信息
     *
     * @param user
     * @return 脱敏后的当前登录用户信息
     */
    LoginMaskedUserVO getLoginMaskedUserVO(User user);

    /**
     * 获取脱敏用户信息
     *
     * @param user
     * @return 脱敏后的用户信息
     */
    MaskedUserVO getMaskedUserVO(User user);

    /**
     * 获取脱敏用户信息列表
     *
     * @param userList
     * @return 脱敏后的用户信息列表
     */
    List<MaskedUserVO> getMaskedUserVOList(List<User> userList);

    /**
     * 获取当前登录用户（后端内部使用）
     *
     * @param request
     * @return 未脱敏的用户信息
     */
    User getLoginUser(HttpServletRequest request);

    /**
     * 用户登出
     *
     * @param request
     */
    boolean userLogout(HttpServletRequest request);

    /**
     * 获取用户查询对象
     *
     * @param userQueryRequest
     * @return
     */
    QueryWrapper<User> getQueryWrapper(UserQueryRequest userQueryRequest);

    /**
     * 判断用户是否是管理员
     *
     * @param user
     * @return
     */
    boolean isAdmin(User user);
}
