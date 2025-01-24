package com.guojiang.guopicturebackend.api.imagesearch;


import com.guojiang.guopicturebackend.api.imagesearch.model.ImageSearchResult;
import com.guojiang.guopicturebackend.api.imagesearch.sub.GetImageFirstUrlApi;
import com.guojiang.guopicturebackend.api.imagesearch.sub.GetImageListApi;
import com.guojiang.guopicturebackend.api.imagesearch.sub.GetImagePageUrlApi;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 识图Api - 门面模式
 */
@Slf4j
public class ImageSearchApiFacade {

    /**
     * 以图搜图（识图）
     *
     * @param imageUrl
     * @return
     */
    public static List<ImageSearchResult> searchImage(String imageUrl) {
        String imagePageUrl = GetImagePageUrlApi.getImagePageUrl(imageUrl);
        String firstUrl = GetImageFirstUrlApi.getImageFirstUrl(imagePageUrl);
        List<ImageSearchResult> imageList = GetImageListApi.getImageList(firstUrl);
        return imageList;
    }
}
