package com.guojiang.guopicturebackend.service.impl;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.guojiang.guopicturebackend.constant.UserConstant;
import com.guojiang.guopicturebackend.exception.ErrorCode;
import com.guojiang.guopicturebackend.exception.ThrowUtils;
import com.guojiang.guopicturebackend.mapper.SpaceMapper;
import com.guojiang.guopicturebackend.model.dto.space.SpaceAddRequest;
import com.guojiang.guopicturebackend.model.dto.space.SpaceQueryRequest;
import com.guojiang.guopicturebackend.model.entity.Space;
import com.guojiang.guopicturebackend.model.entity.SpaceUser;
import com.guojiang.guopicturebackend.model.entity.User;
import com.guojiang.guopicturebackend.model.enums.SpaceLevelEnum;
import com.guojiang.guopicturebackend.model.enums.SpaceRoleEnum;
import com.guojiang.guopicturebackend.model.enums.SpaceTypeEnum;
import com.guojiang.guopicturebackend.model.vo.space.SpaceVO;
import com.guojiang.guopicturebackend.model.vo.user.MaskedUserVO;
import com.guojiang.guopicturebackend.service.SpaceService;
import com.guojiang.guopicturebackend.service.SpaceUserService;
import com.guojiang.guopicturebackend.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author 过江辉
 * @description 针对表【space(空间)】的数据库操作Service实现
 * @createDate 2025-01-20 02:16:26
 */
@Service
public class SpaceServiceImpl extends ServiceImpl<SpaceMapper, Space>
        implements SpaceService {

    @Resource
    private UserService userService;

    @Resource
    private SpaceUserService spaceUserService;

    // 为了方便部署，注释掉分表
//    @Resource
//    @Lazy
//    private DynamicShardingManager dynamicShardingManager;

    /**
     * 编程式事务管理器
     */
    @Resource
    private TransactionTemplate transactionTemplate;

    /**
     * 校验空间合法性
     *
     * @param space
     */
    @Override
    public void validSpace(Space space) {
        ThrowUtils.throwIf(space == null, ErrorCode.PARAMS_ERROR, "空间不存在");
        // 取值等待校验
        String spaceName = space.getSpaceName();
        Integer spaceLevel = space.getSpaceLevel();
        SpaceLevelEnum spaceLevelEnum = SpaceLevelEnum.getEnumByValue(spaceLevel);
        Integer spaceType = space.getSpaceType();
        SpaceTypeEnum spaceTypeEnum = SpaceTypeEnum.getEnumByValue(spaceType);
        // 空间名不能为空
        ThrowUtils.throwIf(StrUtil.isBlank(spaceName), ErrorCode.PARAMS_ERROR, "空间名不能为空");
        // 空间名不能过长
        ThrowUtils.throwIf(StrUtil.isNotBlank(spaceName) && spaceName.length() > 12, ErrorCode.PARAMS_ERROR, "空间名不能超过12个字符");
        // 空间级别不能为空
        ThrowUtils.throwIf(spaceLevel == null || spaceLevelEnum == null, ErrorCode.PARAMS_ERROR, "空间级别不能为空");
        // 空间类型不能为空
        ThrowUtils.throwIf(spaceType == null || spaceTypeEnum == null, ErrorCode.PARAMS_ERROR, "必须指定要创建的空间类型");
        // 空间类型不能非法
        ThrowUtils.throwIf(spaceType == null || spaceTypeEnum == null, ErrorCode.PARAMS_ERROR, "空间类型不存在");
    }

    /**
     * 获取空间封装类
     *
     * @param space
     * @param request
     * @return
     */
    @Override
    public SpaceVO getSpaceVO(Space space, HttpServletRequest request) {
        SpaceVO spaceVO = Space.objToVo(space);
        // 关联查询用户信息
        Long userId = space.getUserId();
        if (userId != null && userId > 0) {
            User user = userService.getById(userId);
            MaskedUserVO maskedUserVO = userService.getMaskedUserVO(user);
            spaceVO.setUser(maskedUserVO);
        }
        return spaceVO;
    }

    /**
     * 分页空间封装类列表
     *
     * @param spacePage
     * @param request
     * @return 空间封装类分页列表
     */
    @Override
    public Page<SpaceVO> getSpaceVOPage(Page<Space> spacePage, HttpServletRequest request) {
        List<Space> spaceList = spacePage.getRecords();
        Page<SpaceVO> spaceVOPage = new Page<>(spacePage.getCurrent(), spacePage.getSize(), spacePage.getTotal());
        if (CollUtil.isEmpty(spaceList)) {
            return spaceVOPage;
        }
        // 对象列表 => 封装对象列表  
        List<SpaceVO> spaceVOList = spaceList.stream().map(Space::objToVo).collect(Collectors.toList());
        // 1. 关联查询用户信息  
        Set<Long> userIdSet = spaceList.stream().map(Space::getUserId).collect(Collectors.toSet());
        Map<Long, List<User>> userIdUserListMap = userService.listByIds(userIdSet).stream()
                .collect(Collectors.groupingBy(User::getId));
        // 2. 填充信息  
        spaceVOList.forEach(spaceVO -> {
            Long userId = spaceVO.getUserId();
            User user = null;
            if (userIdUserListMap.containsKey(userId)) {
                user = userIdUserListMap.get(userId).get(0);
            }
            spaceVO.setUser(userService.getMaskedUserVO(user));
        });
        spaceVOPage.setRecords(spaceVOList);
        return spaceVOPage;
    }

    /**
     * 获取空间查询对象
     *
     * @param spaceQueryRequest
     * @return
     */
    @Override
    public QueryWrapper<Space> getQueryWrapper(SpaceQueryRequest spaceQueryRequest) {
        QueryWrapper<Space> queryWrapper = new QueryWrapper<>();
        if (spaceQueryRequest == null) {
            return queryWrapper;
        }
        // 从对象中取值  
        Long id = spaceQueryRequest.getId();
        Long userId = spaceQueryRequest.getUserId();
        String spaceName = spaceQueryRequest.getSpaceName();
        Integer spaceLevel = spaceQueryRequest.getSpaceLevel();
        Integer spaceType = spaceQueryRequest.getSpaceType();
        String sortField = spaceQueryRequest.getSortField();
        String sortOrder = spaceQueryRequest.getSortOrder();
        // 拼接查询对象
        queryWrapper.eq(ObjUtil.isNotEmpty(id), "id", id);
        queryWrapper.eq(ObjUtil.isNotEmpty(userId), "userId", userId);
        queryWrapper.eq(ObjUtil.isNotEmpty(spaceLevel), "spaceLevel", spaceLevel);
        queryWrapper.eq(ObjUtil.isNotEmpty(spaceType), "spaceType", spaceType);
        queryWrapper.like(StrUtil.isNotBlank(spaceName), "spaceName", spaceName);
        // 排序  
        queryWrapper.orderBy(StrUtil.isNotEmpty(sortField), sortOrder.equals("ascend"), sortField);
        return queryWrapper;
    }

    /**
     * 根据空间级别填充空间对应字段
     *
     * @param space
     */
    @Override
    public void fillSpaceBySpaceLevel(Space space) {
        Integer spaceLevel = space.getSpaceLevel();
        SpaceLevelEnum spaceLevelEnum = SpaceLevelEnum.getEnumByValue(spaceLevel);
        if (spaceLevelEnum != null) {
            // 管理员没有设置最大值的时候，才填充默认值，保证管理员操作的灵活性
            long maxCount = spaceLevelEnum.getMaxCount();
            if (ObjUtil.isEmpty(space.getMaxCount())) {
                space.setMaxCount(maxCount);
            }
            long maxSize = spaceLevelEnum.getMaxSize();
            if (ObjUtil.isEmpty(space.getMaxSize())) {
                space.setMaxSize(maxSize);
            }
        }
    }

    /**
     * 创建空间（一个用户只能创建一个空间）
     *
     * @param spaceAddRequest
     * @param user
     * @return
     */
    @Override
    public long addSpace(SpaceAddRequest spaceAddRequest, User user) {
        // 1. 校验几种权限越界情况
        // 如果用户已经创建了一个空间，则提示无法创建.直接省去后续操作
        Long userId = user.getId();
        boolean exists = this.lambdaQuery()
                .eq(Space::getUserId, userId)
                .eq(Space::getSpaceType, spaceAddRequest.getSpaceType())
                .exists();
        if (SpaceTypeEnum.PRIVATE.getValue() == spaceAddRequest.getSpaceType()) {
            ThrowUtils.throwIf(exists, ErrorCode.OPERATION_ERROR, "您已经创建了私人云空间，无法再次创建");
        } else if (SpaceTypeEnum.TEAM.getValue() == spaceAddRequest.getSpaceType()) {
            ThrowUtils.throwIf(exists, ErrorCode.OPERATION_ERROR, "您已经创建了团队云空间，无法再次创建");
        } else {
            ThrowUtils.throwIf(exists, ErrorCode.OPERATION_ERROR, "只能创建一个私人空间和一个团队空间");
        }
        // 普通用户无法创建会员及以上空间
        ThrowUtils.throwIf(UserConstant.DEFAULT_ROLE.equals(user.getUserRole())
                        && (spaceAddRequest.getSpaceLevel() == SpaceLevelEnum.VIP.getValue()
                        || spaceAddRequest.getSpaceLevel() == SpaceLevelEnum.SVIP.getValue())
                , ErrorCode.NO_AUTH_ERROR, "您是普通用户，无法享受会员空间");
        // 会员无法创建超级会员空间
        ThrowUtils.throwIf(UserConstant.VIP.equals(user.getUserRole())
                        && spaceAddRequest.getSpaceLevel() == SpaceLevelEnum.SVIP.getValue()
                , ErrorCode.NO_AUTH_ERROR, "您已开通会员，升级到超级会员，可享受超级会员空间");
        // 2. 填充实体类数据
        Space space = new Space();
        BeanUtils.copyProperties(spaceAddRequest, space);
        // 如果未设置空间名，自动设置默认空间名
        if (StrUtil.isBlank(space.getSpaceName())) {

            space.setSpaceName(user.getUserName() + "的私有空间");
        }
        // 未设置空间类型，自动设置默认空间类型：私人空间
        if (space.getSpaceType() == null) {
            space.setSpaceType(SpaceTypeEnum.PRIVATE.getValue());
        }
        // 级别参数有误，根据用户身份，自动分配空间
        if (space.getSpaceLevel() == null || space.getSpaceLevel() < 0 || space.getSpaceLevel() > 2) {
            // 如果当前用户是管理员或者超级会员，自动分配超级会员版空间
            if (userService.isAdmin(user) || UserConstant.SVIP.equals(user.getUserRole())) {
                space.setSpaceLevel(SpaceLevelEnum.SVIP.getValue());
            } else if (UserConstant.VIP.equals(user.getUserRole())) {
                // 如果当前用户是会员，自动分配会员版空间
                space.setSpaceLevel(SpaceLevelEnum.VIP.getValue());
            } else if (UserConstant.DEFAULT_ROLE.equals(user.getUserRole())) {
                // 当前用户是普通用户，自动分配普通版空间
                space.setSpaceLevel(SpaceLevelEnum.COMMON.getValue());
            }
        }
        // 填充其他数据
        this.fillSpaceBySpaceLevel(space);
        space.setUserId(userId);
        // 3. 校验参数
        this.validSpace(space);
        // 4. 加锁控制一个用户只能创建一个私人空间和一个团队空间（例如多次点击或者绕过前端发请求）
        String lock = String.valueOf(userId).intern();
        synchronized (lock) {
            Long newSpaceId = transactionTemplate.execute(status -> {
                // 判断用户是否已有空间
                boolean existsInLock = this.lambdaQuery()
                        .eq(Space::getUserId, userId)
                        .eq(Space::getSpaceType, space.getSpaceType())
                        .exists();
                if (SpaceTypeEnum.PRIVATE.getValue() == space.getSpaceType()) {
                    ThrowUtils.throwIf(existsInLock, ErrorCode.OPERATION_ERROR, "您已经创建了私人云空间，无法再次创建");
                } else if (SpaceTypeEnum.TEAM.getValue() == space.getSpaceType()) {
                    ThrowUtils.throwIf(existsInLock, ErrorCode.OPERATION_ERROR, "您已经创建了团队云空间，无法再次创建");
                } else {
                    ThrowUtils.throwIf(existsInLock, ErrorCode.OPERATION_ERROR, "只能创建一个私人空间和一个团队空间");
                }
                // 通过校验，操作数据库创建空间
                boolean addResult = this.save(space);
                ThrowUtils.throwIf(!addResult, ErrorCode.SYSTEM_ERROR, "系统异常，请稍候重试");
                // 如果创建的是团队空间，那么要补充创建者的信息
                if (SpaceTypeEnum.TEAM.getValue() == space.getSpaceType()) {
                    SpaceUser spaceUser = new SpaceUser();
                    spaceUser.setUserId(userId);
                    spaceUser.setSpaceId(space.getId());
                    spaceUser.setSpaceRole(SpaceRoleEnum.ADMIN.getValue());
                    boolean saveSpaceUserResult = spaceUserService.save(spaceUser);
                    ThrowUtils.throwIf(!saveSpaceUserResult, ErrorCode.OPERATION_ERROR, "团队空间管理员信息添加失败，请稍候重试");
                }
                // 为了方便部署，注释掉分表
//                // 对于 超级会员级团队空间 创建分表
//                dynamicShardingManager.createSpacePictureTable(space);
                // 返回新空间Id
                return space.getId();
            });
            return Optional.ofNullable(newSpaceId).orElse(-1L);
        }
    }

    @Override
    public void checkSpaceAuth(Space space, User loginUser) {
        // 仅本人或管理员可编辑
        ThrowUtils.throwIf(!(space.getUserId().equals(loginUser.getId()) || userService.isAdmin(loginUser))
                , ErrorCode.NO_AUTH_ERROR, "无权操作空间");
    }
}




