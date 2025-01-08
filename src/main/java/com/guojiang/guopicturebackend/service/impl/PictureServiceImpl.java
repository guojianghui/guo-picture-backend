package com.guojiang.guopicturebackend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.guojiang.guopicturebackend.model.entity.Picture;
import com.guojiang.guopicturebackend.service.PictureService;
import com.guojiang.guopicturebackend.mapper.PictureMapper;
import org.springframework.stereotype.Service;

/**
* @author 过江辉
* @description 针对表【picture(图片)】的数据库操作Service实现
* @createDate 2025-01-08 21:13:55
*/
@Service
public class PictureServiceImpl extends ServiceImpl<PictureMapper, Picture>
    implements PictureService{

}




