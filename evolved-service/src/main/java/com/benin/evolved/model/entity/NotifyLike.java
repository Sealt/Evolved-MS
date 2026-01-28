package com.benin.evolved.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;


import com.benin.evolved.model.dto.flow.FlowUser;
import lombok.Data;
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
@Data
@TableName("notify_like")
public class NotifyLike implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private Long targetId;

    private Integer typed;

    private Long fromId;

    private Integer isRead;
    @TableField(exist = false)
    private FlowUser user;
    @TableField(exist = false)
    private String detail;

    private LocalDateTime createTime;
}
