package com.benin.evolved.message.model.vo.action;

import com.benin.evolved.message.model.dto.flow.FlowUser;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/15 16:18
 */
@Data
public class CommentVO {
    private Long id;
    private Long targetId;
    private Long userId;
    private FlowUser user;
    private String content;
    private Integer likeCount;
    private Boolean isLike;
    private Integer replyCount;
    private Integer targetType;
    private Long replyUserId;
    private FlowUser replyUser;
    private Long replyCommentId;
    private LocalDateTime commentTime;
    private String commentIp;
    private Boolean isRead;
    private ArrayList<CommentVO> comment;
}
