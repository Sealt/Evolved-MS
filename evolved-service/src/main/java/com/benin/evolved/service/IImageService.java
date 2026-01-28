package com.benin.evolved.service;

import com.benin.evolved.constant.FileConstant;
import com.benin.evolved.model.entity.Image;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface IImageService extends IService<Image> {
    String uploadImage(MultipartFile file, Long userId, String imageType);
}
