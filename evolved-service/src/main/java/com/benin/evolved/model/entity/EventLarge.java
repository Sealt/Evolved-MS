package com.benin.evolved.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;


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
@TableName(value = "event_large",autoResultMap = true)
public class EventLarge implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String largeName;

    private String largeDesc;
    @TableField(typeHandler = FilePrefixHandler.class)
    private String icon;

    private Integer sort;

    private LocalDateTime createTime;
    @TableField(exist = false)
    private List<Event> events;
}
