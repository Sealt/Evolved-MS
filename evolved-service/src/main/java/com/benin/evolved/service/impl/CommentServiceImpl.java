package com.benin.evolved.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.benin.evolved.model.entity.Comment;
import com.benin.evolved.mapper.CommentMapper;
import com.benin.evolved.model.entity.Info;
import com.benin.evolved.service.ICommentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements ICommentService {

    @Override
    public Boolean checkExist(Long targetId) {
        long count = this.count(Wrappers.lambdaQuery(Comment.class).eq(Comment::getId, targetId));
        return count != 0;
    }
}
