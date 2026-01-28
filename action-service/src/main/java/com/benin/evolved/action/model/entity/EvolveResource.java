package com.benin.evolved.action.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.benin.evolved.action.model.vo.flow.ResVO;
import com.benin.evolved.common.handler.ArrayFilePrefixHandle;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;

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
@TableName(value = "resource", autoResultMap = true)
public class EvolveResource implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private Long projectId;

    private Long eventId;

    private String fileList;

    private String content;

    private Integer resourceStatus;

    private Integer viewCount;

    private Integer likeCount;

    private Integer gainCount;

    private Integer starCount;

    private Integer commentStatus;

    private Integer commentCount;

    @TableField(typeHandler = ArrayFilePrefixHandle.class)
    private ArrayList<String> imageList;

    private LocalDateTime publishTime;

    private String publishIp;
    @JsonIgnore
    private Integer isDelete;

    public ResVO convertVO() {
        ResVO resVO = new ResVO();
        BeanUtils.copyProperties(this,resVO);
        return resVO;
    }
}
