package com.benin.evolved.post.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.benin.evolved.common.handler.FilePrefixHandler;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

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
