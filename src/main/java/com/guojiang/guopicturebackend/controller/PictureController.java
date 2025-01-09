package com.guojiang.guopicturebackend.controller;


import cn.hutool.core.util.ObjUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.guojiang.guopicturebackend.annotation.AuthCheck;
import com.guojiang.guopicturebackend.common.BaseResponse;
import com.guojiang.guopicturebackend.common.DeleteRequest;
import com.guojiang.guopicturebackend.common.ResultUtils;
import com.guojiang.guopicturebackend.constant.UserConstant;
import com.guojiang.guopicturebackend.exception.ErrorCode;
import com.guojiang.guopicturebackend.exception.ThrowUtils;
import com.guojiang.guopicturebackend.model.dto.picture.PictureEditRequest;
import com.guojiang.guopicturebackend.model.dto.picture.PictureQueryRequest;
import com.guojiang.guopicturebackend.model.dto.picture.PictureUpdateRequest;
import com.guojiang.guopicturebackend.model.dto.picture.PictureUploadRequest;
import com.guojiang.guopicturebackend.model.entity.Picture;
import com.guojiang.guopicturebackend.model.entity.User;
import com.guojiang.guopicturebackend.model.vo.picture.PictureTagCategoryVO;
import com.guojiang.guopicturebackend.model.vo.picture.PictureVO;
import com.guojiang.guopicturebackend.service.PictureService;
import com.guojiang.guopicturebackend.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/picture")
public class PictureController {

    @Resource
    private UserService userService;

    @Resource
    private PictureService pictureService;

    /**
     * 上传图片（支持重新上传，现阶段管理员使用）
     *
     * @param multipartFile
     * @param pictureUploadRequest
     * @param request
     * @return
     */
    @PostMapping("/upload")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<PictureVO> uploadPicture(
            @RequestPart("file") MultipartFile multipartFile,
            PictureUploadRequest pictureUploadRequest,
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        PictureVO pictureVO = pictureService.uploadPicture(multipartFile, pictureUploadRequest, loginUser);
        return ResultUtils.success(pictureVO);
    }

    /**
     * 删除图片（本人/管理员）
     *
     * @param deleteRequest
     * @param request
     * @return
     */
    @PostMapping("/delete")
    public BaseResponse<Boolean> deletePicture(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        Long deletePictureId = deleteRequest.getId();
        // 校验请求体是否正常
        ThrowUtils.throwIf(deleteRequest == null || deletePictureId <= 0, ErrorCode.PARAMS_ERROR, "deleteRequest为空");
        User loginUser = userService.getLoginUser(request);
        // 校验要删除的数据是否存在
        Picture oldPicture = pictureService.getById(deletePictureId);
        ThrowUtils.throwIf(ObjUtil.isEmpty(oldPicture), ErrorCode.NOT_FOUND_ERROR, "要删除的图片不存在");
        // 仅本人或者管理员可以删除图片
        ThrowUtils.throwIf(!oldPicture.getUserId().equals(loginUser.getId()) && !userService.isAdmin(loginUser)
                , ErrorCode.NO_AUTH_ERROR, "无权删除该图片");
        // 权限验证通过，操作数据库删除图片
        boolean removeResult = pictureService.removeById(deletePictureId);
        ThrowUtils.throwIf(!removeResult, ErrorCode.OPERATION_ERROR, "删除失败，系统错误");
        return ResultUtils.success(true);
    }

    /**
     * 更新图片（仅管理员可用）
     *
     * @param pictureUpdateRequest
     * @return
     */
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updatePicture(@RequestBody PictureUpdateRequest pictureUpdateRequest) {
        Long updatePictureId = pictureUpdateRequest.getId();
        // 判断更新请求体是否正常
        ThrowUtils.throwIf(pictureUpdateRequest == null || updatePictureId <= 0
                , ErrorCode.PARAMS_ERROR);
        // 判断要更新的图片是否存在，不存在无需更新
        Picture updatePicture = pictureService.getById(updatePictureId);
        ThrowUtils.throwIf(ObjUtil.isNull(updatePicture), ErrorCode.NOT_FOUND_ERROR, "要更新的图片不存在");
        // 将实体类和 DTO 进行转换  
        Picture picture = new Picture();
        BeanUtils.copyProperties(pictureUpdateRequest, picture);
        // 注意将 list 转为 string  
        picture.setTags(JSONUtil.toJsonStr(pictureUpdateRequest.getTags()));
        // 设置更新时间
        picture.setUpdateTime(new Date());
        // 图片合法性校验
        pictureService.validPicture(picture);
        // 操作数据库  
        boolean updateResult = pictureService.updateById(picture);
        ThrowUtils.throwIf(!updateResult, ErrorCode.OPERATION_ERROR, "更新失败，系统错误");
        return ResultUtils.success(true);
    }

    /**
     * 根据 id 获取图片（仅管理员可用）
     *
     * @param id
     * @return
     */
    @GetMapping("/get")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Picture> getPictureById(long id) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        // 查询数据库  
        Picture picture = pictureService.getById(id);
        ThrowUtils.throwIf(ObjUtil.isNull(picture), ErrorCode.NOT_FOUND_ERROR, "要获取的图片不存在");
        return ResultUtils.success(picture);
    }

    /**
     * 根据 id 获取图片脱敏
     *
     * @param id
     * @param request
     * @return
     */
    @GetMapping("/get/vo")
    public BaseResponse<PictureVO> getPictureVOById(long id, HttpServletRequest request) {
        BaseResponse<Picture> pictureBaseResponse = this.getPictureById(id);
        Picture picture = pictureBaseResponse.getData();
        return ResultUtils.success(pictureService.getPictureVO(picture, request));
    }

    /**
     * 分页获取图片列表（仅管理员可用）
     *
     * @param pictureQueryRequest
     * @return
     */
    @PostMapping("/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<Picture>> listPictureByPage(@RequestBody PictureQueryRequest pictureQueryRequest) {
        long current = pictureQueryRequest.getCurrent();
        long size = pictureQueryRequest.getPageSize();
        // 查询数据库  
        Page<Picture> picturePage = pictureService.page(new Page<>(current, size),
                pictureService.getQueryWrapper(pictureQueryRequest));
        return ResultUtils.success(picturePage);
    }

    /**
     * 分页获取脱敏图片信息列表
     *
     * @param pictureQueryRequest
     * @param request
     * @return
     */
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<PictureVO>> listPictureVOByPage(
            @RequestBody PictureQueryRequest pictureQueryRequest
            , HttpServletRequest request) {
        long current = pictureQueryRequest.getCurrent();
        long size = pictureQueryRequest.getPageSize();
        // 限制爬虫  
        ThrowUtils.throwIf(size > 50, ErrorCode.PARAMS_ERROR);
        // 查询数据库  
        Page<Picture> picturePage = pictureService.page(new Page<>(current, size),
                pictureService.getQueryWrapper(pictureQueryRequest));
        return ResultUtils.success(pictureService.getPictureVOPage(picturePage, request));
    }

    /**
     * 编辑图片（本人/管理员）
     *
     * @param pictureEditRequest
     * @param request
     * @return
     */
    @PostMapping("/edit")
    public BaseResponse<Boolean> editPicture(@RequestBody PictureEditRequest pictureEditRequest, HttpServletRequest request) {
        long editPictureId = pictureEditRequest.getId();
        // 编辑请求体是否正常
        ThrowUtils.throwIf(pictureEditRequest == null || editPictureId <= 0
                , ErrorCode.PARAMS_ERROR);
        // 判断要编辑的图片是否存在
        Picture editPicture = pictureService.getById(editPictureId);
        ThrowUtils.throwIf(ObjUtil.isNull(editPicture), ErrorCode.NOT_FOUND_ERROR, "要编辑的图片不存在");
        // 在此处将实体类和 DTO 进行转换  
        Picture picture = new Picture();
        BeanUtils.copyProperties(pictureEditRequest, picture);
        // 注意将 list 转为 string  
        picture.setTags(JSONUtil.toJsonStr(pictureEditRequest.getTags()));
        // 设置编辑时间  
        picture.setEditTime(new Date());
        // 数据校验  
        pictureService.validPicture(picture);
        User loginUser = userService.getLoginUser(request);
        // 仅本人或管理员可编辑
        ThrowUtils.throwIf(!editPicture.getUserId().equals(loginUser.getId())
                && !userService.isAdmin(loginUser), ErrorCode.NO_AUTH_ERROR, "无权编辑图片");
        // 操作数据库  
        boolean editResult = pictureService.updateById(picture);
        ThrowUtils.throwIf(!editResult, ErrorCode.OPERATION_ERROR, "编辑失败，系统错误");
        return ResultUtils.success(true);
    }

    /**
     * 获取常见的图片标签】分类列表（主页展示）
     * @return
     */
    @GetMapping("/tag_category")
    public BaseResponse<PictureTagCategoryVO> listPictureTagCategory() {
        PictureTagCategoryVO pictureTagCategoryVO = new PictureTagCategoryVO();
        List<String> tagList = Arrays.asList("热门", "搞笑", "生活", "高清", "艺术", "校园", "背景", "简历", "创意");
        List<String> categoryList = Arrays.asList("模板", "电商", "表情包", "素材", "海报");
        pictureTagCategoryVO.setTagList(tagList);
        pictureTagCategoryVO.setCategoryList(categoryList);
        return ResultUtils.success(pictureTagCategoryVO);
    }
}