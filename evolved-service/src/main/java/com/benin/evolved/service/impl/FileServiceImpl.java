package com.benin.evolved.service.impl;

import cn.hutool.core.util.IdUtil;
import com.benin.evolved.common.ErrorCode;
import com.benin.evolved.exception.BusinessException;
import com.benin.evolved.model.entity.File;
import com.benin.evolved.mapper.FileMapper;
import com.benin.evolved.model.entity.Image;
import com.benin.evolved.model.vo.publish.FileItemVO;
import com.benin.evolved.service.IFileService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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
public class FileServiceImpl extends ServiceImpl<FileMapper, File> implements IFileService {

    @Override
    public Long uploadFile(MultipartFile[] file, Long userId, String fileType, FileItemVO fileItem) {
        MultipartFile uploadFile = null;
        File fileObj = new File();
        if (fileItem.getUploadType().equals("upload")){
            for (MultipartFile targetFile : file) {
                if (targetFile.getOriginalFilename().equals(fileItem.getName()))
                    uploadFile = targetFile;
            }

            // todo 重复文件秒传 md5
            // 获取扩展名
            String originalName = uploadFile.getOriginalFilename();
            String extName = null;
            if (originalName.lastIndexOf('.') != -1) {
                extName = originalName.substring(originalName.lastIndexOf('.'));
            } else
                extName = ".unknow";
            // 获取UUID名称
            String fileName = IdUtil.randomUUID() + extName;
            // 建立路径
            java.io.File dir = new java.io.File("./src/main/resources/static/" + fileType);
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
            java.io.File dest = new java.io.File(realPath + "/" + fileName);
            // 开始上传 TODO 暂不上传
//            try {
//                uploadFile.transferTo(dest);
//            } catch (IllegalStateException | IOException e) {
//                throw new BusinessException(ErrorCode.OPERATION_ERROR, "上传错误");
//            }
            // 拼接数据库数据
            String dataUrl = "/" + fileType + "/" + fileName;
            // 写入数据库
            fileObj.setUrl(dataUrl);
            fileObj.setUserId(userId);
            fileObj.setResId(0L);
            fileObj.setFileName(originalName);
            fileObj.setGold(fileItem.getGold());
            fileObj.setSize(fileItem.getSize());
            fileObj.setType(fileItem.getType());
            fileObj.setPoint(fileItem.getPoint());
            fileObj.setSource(fileItem.getSource());
            fileObj.setUploadType(fileItem.getUploadType());
            fileObj.setSubId(0L);
            this.save(fileObj);
        }
        if (fileItem.getUploadType().equals("third")) {
            fileObj.setUserId(userId);
            fileObj.setResId(0L);
            fileObj.setFileName(fileItem.getName());
            fileObj.setGold(fileItem.getGold());
            fileObj.setSize(fileItem.getSize());
            fileObj.setType(fileItem.getType());
            fileObj.setPoint(fileItem.getPoint());
            fileObj.setSource(fileItem.getSource());
            fileObj.setUploadType(fileItem.getUploadType());
            fileObj.setSubId(0L);
            this.save(fileObj);
        }
        return fileObj.getId();
    }
}
