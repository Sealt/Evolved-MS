package com.benin.evolved.model.entity;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;


import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.benin.evolved.handler.ArrayFilePrefixHandle;
import com.benin.evolved.model.vo.flow.ResVO;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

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
public class Resource implements Serializable {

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
