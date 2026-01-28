package com.benin.evolved.model.entity;

import cn.hutool.json.JSON;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;


import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.benin.evolved.handler.FilePrefixHandler;
import com.fasterxml.jackson.annotation.JsonIgnore;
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
public class Event implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    private String eventName;

    private String eventDesc;
    @TableField(typeHandler = FilePrefixHandler.class)
    private String icon;

    private Integer sort;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer hotIndex;

    private Integer discussCount;
    @TableField(exist = false)
    private Integer followCount;

    private Long userId;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> managerIds;

    private Integer largeId;
    @JsonIgnore
    private Integer isDelete;
    @TableField(exist = false)
    private Boolean isFollow;
}
