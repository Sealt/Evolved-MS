package com.benin.evolved.post.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.benin.evolved.post.model.entity.Node;
import com.benin.evolved.post.model.vo.flow.NodeVO;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface INodeService extends IService<Node> {
    Page<NodeVO> listNodeVO(Page<Node> page, LambdaQueryWrapper<Node> queryWrapper, Long requestUserId);
    NodeVO getNodeVO(Long nodeId,Long requestUserId);
    Boolean checkExist(Long targetId);
}
