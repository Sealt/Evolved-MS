package com.benin.evolved.model.entity;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;

import java.io.File;
import java.io.Serializable;


import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.benin.evolved.handler.FilePrefixHandler;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
@Getter
@Setter
@TableName(autoResultMap = true)
public class Banner implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    @TableField(typeHandler = FilePrefixHandler.class)
    private String bannerFile;

    private String openUrl;

    private String title;

    private Integer sort;

    private Integer categoryId;

    private Integer bannerStatus;

    private String bannerDesc;
}
