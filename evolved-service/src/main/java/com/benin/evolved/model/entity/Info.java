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
import com.benin.evolved.model.vo.flow.InfoVO;
import lombok.Data;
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
@Data
@TableName(autoResultMap = true)
public class Info implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private Long eventId; // TODO 支持多个事件绑定

    private Integer typed;

    private String infoSource;

    private String scopeDetail;
    private String content;

    private Integer infoStatus;

    private Integer viewCount;

    private Integer likeCount;

    private Integer starCount;

    private Integer commentStatus;

    private Integer commentCount;

    private Long hotCommentId;

    @TableField(typeHandler = ArrayFilePrefixHandle.class)
    private ArrayList<String> imageList;

    private LocalDateTime publishTime;

    private String publishIp;

    private Integer isDelete;

    public InfoVO convertVO() {
        var infoVO = new InfoVO();
        BeanUtils.copyProperties(this,infoVO);
        return infoVO;
    }
}
