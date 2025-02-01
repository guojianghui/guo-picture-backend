package com.guojiang.guopicturebackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.guojiang.guopicturebackend.model.dto.space.SpaceAddRequest;
import com.guojiang.guopicturebackend.model.dto.space.SpaceQueryRequest;
import com.guojiang.guopicturebackend.model.dto.spaceuser.SpaceUserAddRequest;
import com.guojiang.guopicturebackend.model.dto.spaceuser.SpaceUserQueryRequest;
import com.guojiang.guopicturebackend.model.entity.Space;
import com.guojiang.guopicturebackend.model.entity.SpaceUser;
import com.baomidou.mybatisplus.extension.service.IService;
import com.guojiang.guopicturebackend.model.entity.User;
import com.guojiang.guopicturebackend.model.vo.space.SpaceVO;
import com.guojiang.guopicturebackend.model.vo.spaceuser.SpaceUserVO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @author 过江辉
 * @description 针对表【space_user(空间用户关联)】的数据库操作Service
 * @createDate 2025-01-31 11:30:31
 */
public interface SpaceUserService extends IService<SpaceUser> {

    /**
     * 新增空间成员
     *
     * @param spaceUserAddRequest
     * @param loginUser
     * @return
     */
    long addSpaceUser(SpaceUserAddRequest spaceUserAddRequest, User loginUser);

    /**
     * 校验空间成员
     *
     * @param spaceUser
     * @param add
     */
    void validSpaceUser(SpaceUser spaceUser, boolean add);

    /**
     * 获取空间成员封装类
     *
     * @param spaceUser
     * @param request
     * @return
     */
    SpaceUserVO getSpaceUserVO(SpaceUser spaceUser, HttpServletRequest request);

    /**
     * 空间成员封装类列表（数量不会太多，不需要分页，获取列表即可）
     *
     * @param SpaceUserList
     * @return
     */
    List<SpaceUserVO> getSpaceUserVOList(List<SpaceUser> SpaceUserList);

    /**
     * 获取空间成员查询对象
     *
     * @param spaceUserQueryRequest
     * @return
     */
    QueryWrapper<SpaceUser> getQueryWrapper(SpaceUserQueryRequest spaceUserQueryRequest);
}
