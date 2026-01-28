package com.benin.evolved.message.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;

import com.benin.evolved.message.model.dto.action.NodeTargetIds;
import com.benin.evolved.message.model.vo.flow.NodeVO;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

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
@TableName(autoResultMap = true)
public class Node implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    private Long eventId;
    @TableField(typeHandler = JacksonTypeHandler.class)
    private NodeTargetIds targetIds;

    private Long userId;

    private String title;

    private String content;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private LocalDateTime publishTime;

    private String publishIp;

    private Integer viewCount;

    private Integer likeCount;

    private Integer starCount;

    private Integer commentStatus;

    private Integer commentCount;
    @JsonIgnore
    private Integer isDelete;

    public NodeVO convertVO() {
        var nodeVO = new NodeVO();
        BeanUtils.copyProperties(this,nodeVO);
        return nodeVO;
    }
}
