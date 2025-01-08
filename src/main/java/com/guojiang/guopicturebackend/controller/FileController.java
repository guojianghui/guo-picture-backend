package com.guojiang.guopicturebackend.controller;

import com.guojiang.guopicturebackend.annotation.AuthCheck;
import com.guojiang.guopicturebackend.common.BaseResponse;
import com.guojiang.guopicturebackend.common.ResultUtils;
import com.guojiang.guopicturebackend.constant.UserConstant;
import com.guojiang.guopicturebackend.exception.BusinessException;
import com.guojiang.guopicturebackend.exception.ErrorCode;
import com.guojiang.guopicturebackend.manager.CosManager;
import com.qcloud.cos.model.COSObject;
import com.qcloud.cos.model.COSObjectInputStream;
import com.qcloud.cos.utils.IOUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;

@Slf4j
@RestController
@RequestMapping("/file")
public class FileController {

    @Resource
    private CosManager cosManager;

    /**
     * 测试文件上传
     *
     * @param multipartFile
     * @return
     */
    @PutMapping("/test/upload")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<String> testUploadFile(@RequestPart("file") MultipartFile multipartFile) {
        // 文件目录
        String filename = multipartFile.getOriginalFilename();
        String filepath = String.format("/test/%s", filename);
        // 创建临时file对象
        File file = null;
        try {
            // 上传文件
            file = File.createTempFile(filepath, null);
            // multipartFile 传输到 file
            multipartFile.transferTo(file);
            // 执行
            cosManager.putObject(filepath, file);
            // 返回可访问的地址
            return ResultUtils.success(filepath);
        } catch (Exception e) {
            log.error("file upload error, filepath = " + filepath, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "上传失败");
        } finally {
            if (file != null) {
                // 删除临时文件
                boolean deleteResult = file.delete();
                if (!deleteResult) {
                    log.error("file delete error, filepath = {}", filepath);
                }
            }
        }
    }

    /**
     * 测试文件下载（管理员使用）
     *
     * @param filepath 文件路径
     * @param response 响应对象
     */
    @GetMapping("/test/download")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public void testDownLoadFile(String filepath, HttpServletResponse response) throws IOException {
        // 创建对象存储流
        COSObjectInputStream cosObjectInput = null;
        // 设置响应头
        try {
            COSObject cosObject = cosManager.getObject(filepath);
            cosObjectInput = cosObject.getObjectContent();
            // 处理下载到的流  
            byte[] bytes = IOUtils.toByteArray(cosObjectInput);
            // 设置响应头  
            response.setContentType("application/octet-stream;charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + filepath);
            // 写入响应  
            response.getOutputStream().write(bytes);
            response.getOutputStream().flush();
        } catch (Exception e) {
            log.error("file download error, filepath = " + filepath, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "下载失败");
        } finally {
            // 释放对象存储流
            if (cosObjectInput != null) {
                cosObjectInput.close();
            }
        }
    }
}
