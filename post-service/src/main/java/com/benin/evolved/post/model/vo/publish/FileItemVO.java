package com.benin.evolved.post.model.vo.publish;

import lombok.Data;

/**
 * @Author Benin
 * @Description
 * @Since 2024/3/27 12:03
 */
@Data
public class FileItemVO {
    private String name;
    private String type;
    private int size;
    private String uploadType;
    private String fileUrl;
    private String getWay;
    private String source;
    private int point;
    private int gold;
}
