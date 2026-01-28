package com.benin.evolved.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import java.time.LocalDateTime;


import com.baomidou.mybatisplus.annotation.TableName;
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
public class File implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private Long resId;

    private String fileName;
    @TableField(typeHandler = FilePrefixHandler.class)
    private String url;

    private int gold;
    private int size;
    private String type;
    private int point;
    private String source;
    private String uploadType;
    private Long subId;

    private Integer gainCount;

    private LocalDateTime uploadTime;
}
