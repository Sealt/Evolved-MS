package com.benin.evolved.service;

import com.benin.evolved.model.entity.File;
import com.baomidou.mybatisplus.extension.service.IService;
import com.benin.evolved.model.vo.publish.FileItemVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface IFileService extends IService<File> {
    Long uploadFile(MultipartFile[] file, Long userId, String fileType, FileItemVO fileItem);
}
