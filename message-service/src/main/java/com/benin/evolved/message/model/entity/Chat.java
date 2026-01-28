package com.benin.evolved.message.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.benin.evolved.message.model.dto.flow.FlowUser;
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

public class Chat implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    private Long fromUid;

    private Long toUid;
    @TableField(exist = false)
    private Integer unReadCount;
    @TableField(exist = false)
    private FlowUser fromUser;
    @TableField(exist = false)
    private FlowUser toUser;
    @TableField(exist = false)
    private Long targetUid;
    private String lastMsgNote;

    private LocalDateTime updateTime;

    private Integer isDelete;
}
