package com.benin.evolved.post.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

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
@TableName("hot_point")

public class HotPoint implements Serializable {

    private static final long serialVersionUID = 1L;
    @JsonIgnore
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private Long targetId;
    private Integer typed;
    @JsonIgnore
    private LocalDateTime batchTime;

    private Long sort;
    @JsonIgnore
    private Integer isDelete;
    @TableField(exist = false)
    private String title;
    @TableField(exist = false)
    private String icon;
}
