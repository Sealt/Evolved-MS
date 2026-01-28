package com.benin.evolved.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.benin.evolved.model.entity.Node;
import com.baomidou.mybatisplus.extension.service.IService;
import com.benin.evolved.model.vo.flow.NodeVO;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface INodeService extends IService<Node> {
    IPage<NodeVO> listNodeVO(Page<Node> page, LambdaQueryWrapper<Node> queryWrapper, Long requestUserId);
    NodeVO getNodeVO(Long nodeId,Long requestUserId);
    Boolean checkExist(Long targetId);
}
