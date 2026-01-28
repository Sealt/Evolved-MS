package com.benin.evolved.action.model.dto.action;

import lombok.Data;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/15 15:52
 */
@Data
public class CommentDTO {
    private Long userId;
    private Long targetId;
    private String content;
    private int targetType;
    private Long replyUserId;
    private Long replyCommentId; // 嵌套一层，楼中楼 不对楼主的回复 仍记录给楼主，但是单独计数
    private Long realCommentId;
}
