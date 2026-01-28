package com.benin.evolved.service;

import com.benin.evolved.model.entity.Comment;
import com.baomidou.mybatisplus.extension.service.IService;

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
