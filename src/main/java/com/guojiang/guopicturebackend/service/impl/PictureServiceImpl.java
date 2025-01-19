package com.guojiang.guopicturebackend.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.guojiang.guopicturebackend.exception.BusinessException;
import com.guojiang.guopicturebackend.exception.ErrorCode;
import com.guojiang.guopicturebackend.exception.ThrowUtils;
import com.guojiang.guopicturebackend.manager.CosManager;
import com.guojiang.guopicturebackend.manager.upload.FilePictureUpload;
import com.guojiang.guopicturebackend.manager.upload.PictureUploadTemplate;
import com.guojiang.guopicturebackend.manager.upload.UrlPictureUpload;
import com.guojiang.guopicturebackend.mapper.PictureMapper;
import com.guojiang.guopicturebackend.model.dto.file.UploadPictureResult;
import com.guojiang.guopicturebackend.model.dto.picture.PictureQueryRequest;
import com.guojiang.guopicturebackend.model.dto.picture.PictureReviewRequest;
import com.guojiang.guopicturebackend.model.dto.picture.PictureUploadByBatchRequest;
import com.guojiang.guopicturebackend.model.dto.picture.PictureUploadRequest;
import com.guojiang.guopicturebackend.model.entity.Picture;
import com.guojiang.guopicturebackend.model.entity.User;
import com.guojiang.guopicturebackend.model.enums.PictureReviewStatusEnum;
import com.guojiang.guopicturebackend.model.enums.UserRoleEnum;
import com.guojiang.guopicturebackend.model.vo.picture.PictureVO;
import com.guojiang.guopicturebackend.model.vo.user.MaskedUserVO;
import com.guojiang.guopicturebackend.service.PictureService;
import com.guojiang.guopicturebackend.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author 过江辉
 * @description 针对表【picture(图片)】的数据库操作Service实现
 * @createDate 2025-01-08 21:13:55
 */
@Service
@Slf4j
public class PictureServiceImpl extends ServiceImpl<PictureMapper, Picture>
        implements PictureService {

    @Resource
    private UserService userService;

    @Resource
    private FilePictureUpload filePictureUpload;

    @Resource
    private UrlPictureUpload urlPictureUpload;
    
    @Resource
    private CosManager cosManager;

    /**
     * 上传/编辑图片（公共图库）
     *
     * @param inputSource          文件输入源
     * @param pictureUploadRequest
     * @param loginUser
     * @return
     */
    @Override
    public PictureVO uploadPicture(Object inputSource, PictureUploadRequest pictureUploadRequest, User loginUser) {
        // 1. 校验参数
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NO_AUTH_ERROR, "请先登录");
        ThrowUtils.throwIf(inputSource == null, ErrorCode.PARAMS_ERROR, "图片为空");
        // 2. 判断是更新还是新增
        Long pictureId = null;
        if (pictureUploadRequest != null) {
            pictureId = pictureUploadRequest.getId();
        }
        // 如果是更新图片操作
        if (pictureId != null) {
            // 校验图片是否存在数据库，不存在则操作失败
            Picture picture = this.getById(pictureId);
            ThrowUtils.throwIf(picture == null, ErrorCode.NOT_FOUND_ERROR, "图片不存在，无法更新");
            // 仅本人或管理员可更新（编辑）图片
            ThrowUtils.throwIf(!(userService.isAdmin(loginUser) || picture.getUserId().equals(loginUser.getId()))
                    , ErrorCode.NO_AUTH_ERROR, "无权编辑图片");
            // 更新需要先删除对象存储中的旧图片数据
            this.clearCosPictureFile(picture);
        }
        // 3. 上传图片到公共图库，得到图片信息
        // 公共图库前缀：public/userId
        String uploadPathPrefix = String.format("public/%s", loginUser.getId());
        // 根据 inputSource 的类型区分上传方式
        PictureUploadTemplate pictureUploadTemplate = filePictureUpload;
        if (inputSource instanceof String) {
            pictureUploadTemplate = urlPictureUpload;
        }
        UploadPictureResult uploadPictureResult = pictureUploadTemplate.uploadPicture(inputSource, uploadPathPrefix);
        // 4. 构造入库对象
        Picture picture = new Picture();
        picture.setUrl(uploadPictureResult.getUrl());
        picture.setThumbnailUrl(uploadPictureResult.getThumbnailUrl());
        picture.setOriginUrl(uploadPictureResult.getOriginUrl());
        String picName = uploadPictureResult.getPicName();
        // 如果图片上传请求体中传递了图片名称，则默认选择，这样可以提供批量上传图片时，管理员自由定义图片名称的功能
        if (pictureUploadRequest != null && StrUtil.isNotBlank(pictureUploadRequest.getPicName())) {
            picName = pictureUploadRequest.getPicName();
        }
        picture.setName(picName);
        picture.setPicSize(uploadPictureResult.getPicSize());
        picture.setPicWidth(uploadPictureResult.getPicWidth());
        picture.setPicHeight(uploadPictureResult.getPicHeight());
        picture.setPicScale(uploadPictureResult.getPicScale());
        picture.setPicFormat(uploadPictureResult.getPicFormat());
        picture.setUserId(loginUser.getId());
        // 如果批量创建图片设置了分类和标签，则补充
        if (StrUtil.isNotBlank(pictureUploadRequest.getCategory())) {
            picture.setCategory(pictureUploadRequest.getCategory());
        }
        if (CollUtil.isNotEmpty(pictureUploadRequest.getTags())) {
            picture.setTags(JSONUtil.toJsonStr(pictureUploadRequest.getTags()));
        }
        // 补充审核参数
        this.fillReviewParams(picture, loginUser);
        // 5. 插入数据到数据库
        // 如果pictureId不为空，表示更新，否则是新增
        if (pictureId != null) {
            // 补充id和编辑时间（有id才能知道已经存在数据，自动判别为更新操作）
            picture.setId(pictureId);
            picture.setEditTime(new Date());
        }
        // 通过 saveOrUpdate 根据是否有id 自动更新或者新增图片对象
        boolean uploadResult = this.saveOrUpdate(picture);
        ThrowUtils.throwIf(!uploadResult, ErrorCode.OPERATION_ERROR, "图片上传数据库失败");
        return Picture.objToVo(picture);
    }

    /**
     * 获取图片查询对象
     *
     * @param pictureQueryRequest
     * @return
     */
    @Override
    public QueryWrapper<Picture> getQueryWrapper(PictureQueryRequest pictureQueryRequest) {
        QueryWrapper<Picture> queryWrapper = new QueryWrapper<>();
        if (pictureQueryRequest == null) {
            return queryWrapper;
        }
        // 从对象中取值  
        Long id = pictureQueryRequest.getId();
        String name = pictureQueryRequest.getName();
        String introduction = pictureQueryRequest.getIntroduction();
        String category = pictureQueryRequest.getCategory();
        List<String> tags = pictureQueryRequest.getTags();
        Long picSize = pictureQueryRequest.getPicSize();
        Integer picWidth = pictureQueryRequest.getPicWidth();
        Integer picHeight = pictureQueryRequest.getPicHeight();
        Double picScale = pictureQueryRequest.getPicScale();
        String picFormat = pictureQueryRequest.getPicFormat();
        String searchText = pictureQueryRequest.getSearchText();
        Long userId = pictureQueryRequest.getUserId();
        Integer reviewStatus = pictureQueryRequest.getReviewStatus();
        String reviewMessage = pictureQueryRequest.getReviewMessage();
        Long reviewerId = pictureQueryRequest.getReviewerId();
        String sortField = pictureQueryRequest.getSortField();
        String sortOrder = pictureQueryRequest.getSortOrder();
        // 从多字段（图片名、图片简介、图片分类、图片标签）中模糊匹配
        if (StrUtil.isNotBlank(searchText)) {
            // 需要拼接查询条件  
            queryWrapper.and(qw -> qw.like("name", searchText)
                    .or()
                    .like("introduction", searchText)
                    .or()
                    .like("category", searchText)
                    .or()
                    .like("tags", searchText)
            );
        }
        queryWrapper.eq(ObjUtil.isNotEmpty(id), "id", id);
        queryWrapper.eq(ObjUtil.isNotEmpty(userId), "userId", userId);
        queryWrapper.like(StrUtil.isNotBlank(name), "name", name);
        queryWrapper.like(StrUtil.isNotBlank(introduction), "introduction", introduction);
        queryWrapper.like(StrUtil.isNotBlank(picFormat), "picFormat", picFormat);
        queryWrapper.like(StrUtil.isNotBlank(category), "category", category);
        queryWrapper.like(StrUtil.isNotBlank(reviewMessage), "reviewMessage", reviewMessage);
        queryWrapper.eq(ObjUtil.isNotEmpty(picWidth), "picWidth", picWidth);
        queryWrapper.eq(ObjUtil.isNotEmpty(picHeight), "picHeight", picHeight);
        queryWrapper.eq(ObjUtil.isNotEmpty(picSize), "picSize", picSize);
        queryWrapper.eq(ObjUtil.isNotEmpty(picScale), "picScale", picScale);
        queryWrapper.eq(ObjUtil.isNotEmpty(reviewStatus), "reviewStatus", reviewStatus);
        queryWrapper.eq(ObjUtil.isNotEmpty(reviewerId), "reviewerId", reviewerId);
        // JSON 数组查询  
        if (CollUtil.isNotEmpty(tags)) {
            for (String tag : tags) {
                queryWrapper.like("tags", "\"" + tag + "\"");
            }
        }
        // 排序  
        queryWrapper.orderBy(StrUtil.isNotEmpty(sortField), sortOrder.equals("ascend"), sortField);
        return queryWrapper;
    }


    /**
     * 获得图片视图信息
     *
     * @param picture
     * @param request
     * @return
     */
    @Override
    public PictureVO getPictureVO(Picture picture, HttpServletRequest request) {
        PictureVO pictureVO = Picture.objToVo(picture);
        // 关联查询用户信息
        Long userId = picture.getUserId();
        if (userId != null && userId > 0) {
            User user = userService.getById(userId);
            MaskedUserVO maskedUserVO = userService.getMaskedUserVO(user);
            pictureVO.setUser(maskedUserVO);
        }
        return pictureVO;
    }

    /**
     * 分页获取图片封装  
     */
    /**
     * 分页获取图片封装
     */
    @Override
    public Page<PictureVO> getPictureVOPage(Page<Picture> picturePage, HttpServletRequest request) {
        List<Picture> pictureList = picturePage.getRecords();
        Page<PictureVO> pictureVOPage = new Page<>(picturePage.getCurrent(), picturePage.getSize(), picturePage.getTotal());
        if (CollUtil.isEmpty(pictureList)) {
            return pictureVOPage;
        }
        // 对象列表 => 封装对象列表  
        List<PictureVO> pictureVOList = pictureList.stream().map(Picture::objToVo).collect(Collectors.toList());
        // 1. 关联查询用户信息  
        Set<Long> userIdSet = pictureList.stream().map(Picture::getUserId).collect(Collectors.toSet());
        Map<Long, List<User>> userIdUserListMap = userService.listByIds(userIdSet).stream()
                .collect(Collectors.groupingBy(User::getId));
        // 2. 填充信息  
        pictureVOList.forEach(pictureVO -> {
            Long userId = pictureVO.getUserId();
            User user = null;
            if (userIdUserListMap.containsKey(userId)) {
                user = userIdUserListMap.get(userId).get(0);
            }
            pictureVO.setUser(userService.getMaskedUserVO(user));
        });
        pictureVOPage.setRecords(pictureVOList);
        return pictureVOPage;
    }


    /**
     * 图片合法性校验
     *
     * @param picture
     */
    @Override
    public void validPicture(Picture picture) {
        ThrowUtils.throwIf(picture == null, ErrorCode.PARAMS_ERROR, "图片不存在");
        // 取值等待校验
        Long id = picture.getId();
        String url = picture.getUrl();
        String introduction = picture.getIntroduction();
        // 修改数据时，id不能为空
        ThrowUtils.throwIf(ObjUtil.isNull(id), ErrorCode.PARAMS_ERROR, "图片id不能为空");
        // 如果传递了url（url不为空），则校验
        if (StrUtil.isNotBlank(url)) {
            ThrowUtils.throwIf(url.length() > 1024, ErrorCode.PARAMS_ERROR, "图片url过长");
        }
        // 如果有图片introduction，则校验
        if (StrUtil.isNotBlank(introduction)) {
            ThrowUtils.throwIf(introduction.length() > 800, ErrorCode.PARAMS_ERROR, "图片简介过长");
        }
    }

    /**
     * 图片审核
     *
     * @param pictureReviewRequest
     * @param loginUser
     */
    @Override
    public void doPictureReview(PictureReviewRequest pictureReviewRequest, User loginUser) {
        Long reviewPictureId = pictureReviewRequest.getId();
        Integer reviewStatus = pictureReviewRequest.getReviewStatus();
        String reviewMessage = pictureReviewRequest.getReviewMessage();
        PictureReviewStatusEnum reviewStatusEnum = PictureReviewStatusEnum.getEnumByValue(reviewStatus);
        // 1. 校验参数
        ThrowUtils.throwIf(pictureReviewRequest == null, ErrorCode.PARAMS_ERROR, "pictureReviewRequest为空");

        ThrowUtils.throwIf(reviewPictureId == null || reviewStatusEnum == null, ErrorCode.PARAMS_ERROR, "审核图片请求体参数有误");
        // 审核操作中 不能把已经通过的图片设置为待审核
        ThrowUtils.throwIf(PictureReviewStatusEnum.REVIEWING.equals(reviewStatus), ErrorCode.PARAMS_ERROR, "已过审图片不能设置为待审核");
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NO_AUTH_ERROR, "请先登录");
        // 2. 判断图片是否存在
        Picture reviewPicture = this.getById(reviewPictureId);
        ThrowUtils.throwIf(reviewPicture == null, ErrorCode.NOT_FOUND_ERROR, "要审核的图片不存在");
        // 3. 审核状态是否重复
        ThrowUtils.throwIf(reviewPicture.getReviewStatus() == reviewStatus
                , ErrorCode.OPERATION_ERROR, "图片已经是该审核状态 请勿重复审核");
        // 4. 数据库操作
        Picture updatePicture = new Picture();
        BeanUtils.copyProperties(pictureReviewRequest, updatePicture);
        updatePicture.setReviewerId(loginUser.getId());
        updatePicture.setReviewTime(new Date());
        boolean updateReviewStatusResult = this.updateById(updatePicture);
        if (!updateReviewStatusResult) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "审核失败 系统错误");
        }
    }

    /**
     * 在上传、更新、编辑图片以后填充审核相关参数
     *
     * @param picture
     * @param loginUser
     */
    @Override
    public void fillReviewParams(Picture picture, User loginUser) {
        // 如果是管理员
        if (userService.isAdmin(loginUser)) {
            // 自动过审
            picture.setReviewStatus(PictureReviewStatusEnum.PASS.getValue());
            picture.setReviewerId(loginUser.getId());
            picture.setReviewMessage("管理员自动过审");
            picture.setReviewTime(new Date());
        } else {
            // 非管理创建、编辑图片，默认状态都是待审核
            picture.setReviewStatus(PictureReviewStatusEnum.REVIEWING.getValue());
        }
    }

    /**
     * 批量抓取和创建图片（管理员使用）
     *
     * @param pictureUploadByBatchRequest
     * @param loginUser
     * @return 批量抓取的图片数
     */
    @Override
    public Integer uploadPictureByBatch(PictureUploadByBatchRequest pictureUploadByBatchRequest, User loginUser) {
        // 1. 校验参数
        // 管理员才能使用
        ThrowUtils.throwIf(!UserRoleEnum.ADMIN.getValue().equals(loginUser.getUserRole()), ErrorCode.NO_AUTH_ERROR, "无权限");
        // 常规参数校验
        ThrowUtils.throwIf(pictureUploadByBatchRequest == null, ErrorCode.PARAMS_ERROR, "pictureUploadByBatchRequest为空");
        String searchText = pictureUploadByBatchRequest.getSearchText();
        Integer count = pictureUploadByBatchRequest.getCount();
        if (ObjUtil.isEmpty(count)) {
            count = 10;
        } else {
            if (count > 30) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "最多抓取30条");
            }
        }
        // 2. 抓取内容
        String fetchUrl = String.format("https://cn.bing.com/images/async?q=%s&mmasync=1", searchText);
        Document document;
        try {
            document = Jsoup.connect(fetchUrl).get();
        } catch (IOException e) {
            log.error("Jsoup获取页面失败", e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "Jsoup获取页面失败，请稍候重试");
        }
        // 3. 解析内容
        // 获得外层元素
        Element div = document.getElementsByClass("dgControl").first();
        if (ObjUtil.isEmpty(div)) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "获取元素失败，请稍候重试");
        }
        // 获得图片元素列表
        Elements imgElementList = div.select("img.mimg");
        // 上传成功的数量
        int uploadCount = 0;
        // 图片前缀
        String namePrefix = pictureUploadByBatchRequest.getNamePrefix();
        // 如果名称前缀为空，默认设置为搜索词
        if (StrUtil.isBlank(namePrefix)) {
            namePrefix = searchText;
        }
        // 分类标签字段
        List<String> tags = pictureUploadByBatchRequest.getTags();
        String category = pictureUploadByBatchRequest.getCategory();
        // 遍历元素，依次上传图片
        for (Element imgElement : imgElementList) {
            String fileUrl = imgElement.attr("src");
            if (StrUtil.isBlank(fileUrl)) {
                log.info("当前链接为空，已跳过: {}", fileUrl);
                continue;
            }
            // 处理图片上传地址，防止出现转义问题  
            int questionMarkIndex = fileUrl.indexOf("?");
            if (questionMarkIndex > -1) {
                fileUrl = fileUrl.substring(0, questionMarkIndex);
            }
            // 上传图片  
            PictureUploadRequest pictureUploadRequest = new PictureUploadRequest();
            pictureUploadRequest.setFileUrl(fileUrl);
            pictureUploadRequest.setPicName(namePrefix + (uploadCount + 1));
            pictureUploadRequest.setCategory(category);
            pictureUploadRequest.setTags(tags);
            try {
                PictureVO pictureVO = this.uploadPicture(fileUrl, pictureUploadRequest, loginUser);
                uploadCount++;
            } catch (Exception e) {
                log.error("图片上传失败", e);
                continue;
            }
            if (uploadCount >= count) {
                break;
            }
        }
        return uploadCount;
    }

    /**
     * 清理对象存储图片文件
     *
     * @param picture
     * @return
     */
    @Async
    @Override
    public void clearCosPictureFile(Picture picture) {
        // 1. 判断图片是否被多条数据关联（如果有秒传业务，这是必须判断的逻辑）
        String pictureOriginUrl = picture.getOriginUrl();
        long count = this.lambdaQuery().eq(Picture::getOriginUrl, pictureOriginUrl).count();
        // 找不到图片直接报错，给出提示信息
        ThrowUtils.throwIf(count < 1,ErrorCode.PARAMS_ERROR, "要删除的图片不存在");
        // 不止一条数据用到了这张图片，无法清理，给出提示信息
        ThrowUtils.throwIf(count > 1,ErrorCode.OPERATION_ERROR, "该图片关联多条数据，无法直接删除，请整理后再删除");
        // 2. 执行删除
        // 先删除 webp 压缩图
        String pictureUrl = picture.getUrl();
        if (StrUtil.isNotBlank(pictureUrl)) {
            cosManager.deleteObject(pictureUrl);
        }
        // 再删缩略图
        String thumbnailUrl = picture.getThumbnailUrl();
        if (StrUtil.isNotBlank(thumbnailUrl)) {
            cosManager.deleteObject(thumbnailUrl);
        }
        // 再删原图
        if (StrUtil.isNotBlank(pictureOriginUrl)) {
            cosManager.deleteObject(pictureOriginUrl);
        }
    }
}




