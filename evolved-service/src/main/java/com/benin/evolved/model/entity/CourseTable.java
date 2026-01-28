package com.benin.evolved.model.entity;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;


import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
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
@TableName("course_table")

public class CourseTable implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String room;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private JSONObject mon;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private JSONObject tue;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private JSONObject wed;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private JSONObject thu;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private JSONObject fri;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private JSONObject sat;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private JSONObject sun;
}
