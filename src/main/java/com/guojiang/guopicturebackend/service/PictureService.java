package com.guojiang.guopicturebackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.guojiang.guopicturebackend.model.dto.picture.PictureQueryRequest;
import com.guojiang.guopicturebackend.model.dto.picture.PictureReviewRequest;
import com.guojiang.guopicturebackend.model.dto.picture.PictureUploadByBatchRequest;
import com.guojiang.guopicturebackend.model.dto.picture.PictureUploadRequest;
import com.guojiang.guopicturebackend.model.entity.Picture;
import com.guojiang.guopicturebackend.model.entity.User;
import com.guojiang.guopicturebackend.model.vo.picture.PictureVO;
import io.swagger.models.auth.In;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

/**
 * @author 过江辉
 * @description 针对表【picture(图片)】的数据库操作Service
 * @createDate 2025-01-08 21:13:55
 */
public interface PictureService extends IService<Picture> {

    /**
     * 上传图片
     *
     * @param inputSource          文件输入源
     * @param pictureUploadRequest
     * @param loginUser
     * @return
     */
    PictureVO uploadPicture(Object inputSource, PictureUploadRequest pictureUploadRequest, User loginUser);


    /**
     * 获取图片查询对象
     *
     * @param pictureQueryRequest
     * @return
     */
    QueryWrapper<Picture> getQueryWrapper(PictureQueryRequest pictureQueryRequest);

    /**
     * 获得脱敏图片信息
     *
     * @param picture
     * @param request
     * @return
     */
    PictureVO getPictureVO(Picture picture, HttpServletRequest request);

    /**
     * 分页获取脱敏图片信息列表
     *
     * @param picturePage
     * @param request
     * @return 脱敏后的图片信息分页列表
     */
    Page<PictureVO> getPictureVOPage(Page<Picture> picturePage, HttpServletRequest request);

    /**
     * 校验图片合法性
     *
     * @param picture
     */
    void validPicture(Picture picture);

    /**
     * 图片审核
     *
     * @param pictureReviewRequest
     * @param loginUser
     */
    void doPictureReview(PictureReviewRequest pictureReviewRequest, User loginUser);

    /**
     * 在上传、更新、编辑图片以后填充审核相关参数
     *
     * @param picture
     * @param loginUser
     */
    void fillReviewParams(Picture picture, User loginUser);

    /**
     * 批量抓取和创建图片（管理员使用）
     *
     * @param pictureUploadByBatchRequest
     * @param loginUser
     * @return 批量抓取的图片数
     */
    Integer uploadPictureByBatch(PictureUploadByBatchRequest pictureUploadByBatchRequest, User loginUser);

    /**
     * 清理对象存储图片文件
     *
     * @param picture
     * @return
     */
    void clearCosPictureFile(Picture picture);
}
