package com.benin.evolved.post.model.vo.publish;

import com.baomidou.mybatisplus.annotation.TableField;
import com.benin.evolved.common.annotation.AutoResultMap;
import com.benin.evolved.common.handler.FilePrefixHandler;
import lombok.Data;

/**
 * @Author Benin
 * @Description
 * @Since 2024/3/26 21:40
 */
@Data
@AutoResultMap
public class ProjectItemVO {
    private Long id;
    private String projectName;
    @TableField(typeHandler = FilePrefixHandler.class)
    private String icon;
    private int sort;
    private int hotIndex;
    private int resourceCount;
}
