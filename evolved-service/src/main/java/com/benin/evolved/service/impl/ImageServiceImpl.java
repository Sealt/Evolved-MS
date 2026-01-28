package com.benin.evolved.service.impl;

import cn.hutool.core.util.IdUtil;
import com.benin.evolved.common.ErrorCode;
import com.benin.evolved.constant.FileConstant;
import com.benin.evolved.exception.BusinessException;
import com.benin.evolved.model.entity.Image;
import com.benin.evolved.mapper.ImageMapper;
import com.benin.evolved.service.IImageService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
@Service
public class ImageServiceImpl extends ServiceImpl<ImageMapper, Image> implements IImageService {
    @Value("${web.uploadPath}")
    private String uploadPath;

    @Override
    public String uploadImage(MultipartFile file, Long userId, String imageType) {
        // todo 重复图片秒传 md5
        if (file.isEmpty()) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "上传错误");
        }
        // 获取扩展名
        String originalName = file.getOriginalFilename();
        String extName = null;
        if (originalName.lastIndexOf('.') != -1) {
            extName = originalName.substring(originalName.lastIndexOf('.'));
        } else
            extName = ".jpg";
        // 获取UUID名称
        String fileName = IdUtil.randomUUID() + extName;
        // 建立路径
        File dir = new File(uploadPath+imageType);
        if (!dir.exists()) {
            dir.mkdirs(); // 创建目录
        }
        String realPath = null; // 获取真实路径
        try {
            realPath = dir.getCanonicalPath();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        // 获取上传文件的File对象
        File dest = new File(realPath + "/" + fileName);
        // 开始上传
        try {
            file.transferTo(dest);
        } catch (IllegalStateException | IOException e) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "上传错误");
        }
        // 拼接数据库数据
        String dataUrl = "/"+imageType+"/" + fileName;
        // 写入Image数据库
        Image image = new Image();
        image.setFileUrl(dataUrl);
        image.setTargetId(userId);
        this.save(image);

        return dataUrl;
    }
}
