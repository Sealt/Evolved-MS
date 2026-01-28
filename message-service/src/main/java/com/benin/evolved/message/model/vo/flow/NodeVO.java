package com.benin.evolved.message.model.vo.flow;

import com.benin.evolved.message.model.dto.action.NodeTargetIds;
import com.benin.evolved.message.model.dto.flow.FlowEvent;
import com.benin.evolved.message.model.dto.flow.FlowUser;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/12 14:09
 */
@Data
public class NodeVO {
    private Long id;
    private Long eventId;
    private FlowEvent event;
    private NodeTargetIds targetIds;
    private Long userId;
    private FlowUser user;
    private String title;
    private String content;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime publishTime;
    private String publishIp;
    private Boolean isStar;
    private Boolean isLike;
    private Integer viewCount;
    private Integer likeCount;
    private Integer starCount;
    private Integer commentStatus;
    private Integer commentCount;
}
