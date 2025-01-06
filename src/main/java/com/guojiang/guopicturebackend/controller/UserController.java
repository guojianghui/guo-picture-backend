package com.guojiang.guopicturebackend.controller;


import com.guojiang.guopicturebackend.common.BaseResponse;
import com.guojiang.guopicturebackend.common.ResultUtils;
import com.guojiang.guopicturebackend.exception.ErrorCode;
import com.guojiang.guopicturebackend.exception.ThrowUtils;
import com.guojiang.guopicturebackend.model.dto.user.UserLoginRequest;
import com.guojiang.guopicturebackend.model.dto.user.UserRegisterRequest;
import com.guojiang.guopicturebackend.model.entity.User;
import com.guojiang.guopicturebackend.model.vo.LoginMaskedUserVO;
import com.guojiang.guopicturebackend.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/user")
public class UserController {
    @Resource
    private UserService userService;

    /**
     * 用户注册
     *
     * @param userRegisterRequest
     * @return
     */
    
    @PostMapping("/register")
    public BaseResponse<Long> userRegister(@RequestBody UserRegisterRequest userRegisterRequest) {
        ThrowUtils.throwIf(userRegisterRequest == null, ErrorCode.PARAMS_ERROR, "userRegisterRequest为空");
        String userAccount = userRegisterRequest.getUserAccount();
        String userPassword = userRegisterRequest.getUserPassword();
        String checkPassword = userRegisterRequest.getCheckPassword();
        long newUserId = userService.userRegister(userAccount, userPassword, checkPassword);
        return ResultUtils.success(newUserId);
    }

    /**
     * 用户登录
     *
     * @param userLoginRequest
     * @return
     */
    @PostMapping("/login")
    public BaseResponse<LoginMaskedUserVO> userLogin(@RequestBody UserLoginRequest userLoginRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(userLoginRequest == null, ErrorCode.PARAMS_ERROR, "userLoginRequest为空");
        String userAccount = userLoginRequest.getUserAccount();
        String userPassword = userLoginRequest.getUserPassword();
        LoginMaskedUserVO loginMaskedUserVO = userService.userLogin(userAccount, userPassword, request);
        return ResultUtils.success(loginMaskedUserVO);
    }

    /**
     * 获取脱敏当前登录用户信息
     *
     * @param request
     * @return 脱敏后的当前登录用户信息
     */
    @GetMapping("/get/login")
    public BaseResponse<LoginMaskedUserVO> getLoginMaskedUser(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        LoginMaskedUserVO loginMaskedUserVO = userService.getLoginMaskedUserVO(loginUser);
        return ResultUtils.success(loginMaskedUserVO);
    }

    /**
     * 用户登出
     *
     * @param request
     * @return
     */
    @PostMapping("/logout")
    public BaseResponse<Boolean> userLogout(HttpServletRequest request) {
        ThrowUtils.throwIf(request == null, ErrorCode.PARAMS_ERROR);
        boolean logoutResult = userService.userLogout(request);
        return ResultUtils.success(logoutResult);
    }
}
