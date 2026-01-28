package com.benin.evolved.message.model.vo.flow;

import com.benin.evolved.message.model.dto.flow.FlowEvent;
import com.benin.evolved.message.model.dto.flow.FlowUser;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/11 15:48
 */
@Data
public class InfoVO {
    private Long id;
    private Long userId; // 用户名、头像、校区、学院
    private Integer typed;
    private FlowUser user;
    private Long eventId; // 图标、名称
    private FlowEvent event;
    private String infoSource;
    private String scopeDetail;
    private String content;
    private Integer infoStatus;
    private Boolean isStar;
    private Boolean isLike;
    private Integer viewCount;
    private Integer likeCount;
    private Integer starCount;
    private Integer commentStatus;
    private Integer commentCount;
    private Long hotCommentId;
    private ArrayList<String> imageList;
    private LocalDateTime publishTime;
    private String publishIp;
}
