package com.benin.evolved.message.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.benin.evolved.message.model.vo.action.CommentVO;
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

public class Comment implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    private Long targetId;

    private Long userId;

    private String content;

    private Integer likeCount;

    private Integer replyCount;

    private Integer targetType;

    private Long replyUserId;

    private Long replyCommentId;

    private LocalDateTime commentTime;

    private String commentIp;

    private Integer isDelete;

    public CommentVO convertVO(){
        CommentVO commentVO = new CommentVO();
        BeanUtils.copyProperties(this,commentVO);
        return commentVO;
    }
}
