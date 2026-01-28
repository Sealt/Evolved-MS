package com.benin.evolved.post.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.benin.evolved.post.model.entity.Image;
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
