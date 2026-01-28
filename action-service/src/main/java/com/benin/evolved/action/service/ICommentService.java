package com.benin.evolved.action.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.benin.evolved.action.model.entity.Comment;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface ICommentService extends IService<Comment> {
    Boolean checkExist(Long targetId);
}
