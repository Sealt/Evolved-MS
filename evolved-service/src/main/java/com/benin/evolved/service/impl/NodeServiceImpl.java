package com.benin.evolved.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.benin.evolved.common.ErrorCode;
import com.benin.evolved.exception.BusinessException;
import com.benin.evolved.model.dto.flow.FlowUser;
import com.benin.evolved.model.entity.*;
import com.benin.evolved.mapper.NodeMapper;
import com.benin.evolved.model.vo.flow.InfoVO;
import com.benin.evolved.model.vo.flow.NodeVO;
import com.benin.evolved.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.benin.evolved.utils.NetUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
@Service
public class NodeServiceImpl extends ServiceImpl<NodeMapper, Node> implements INodeService {

    @Resource
    IUserService userService;
    @Resource
    IEventService eventService;
    @Resource
    ILikedService likedService;
    @Resource
    IStarService starService;
    @Override
    public IPage<NodeVO> listNodeVO(Page<Node> page, LambdaQueryWrapper<Node> queryWrapper, Long requestUserId) {
        // 拿到基础InfoVO列表
        Page<Node> nodes = this.page(page,queryWrapper);
        if (nodes.getTotal() == 0 && nodes.getRecords().isEmpty())
            return new Page<>(0,-1);
        IPage<NodeVO> nodeVOS = nodes.convert(Node::convertVO);
        // 取出userId置换用户数据
        var records = nodeVOS.getRecords();
        Set<Long> userIds = records.stream().map(NodeVO::getUserId).collect(Collectors.toSet());
        List<FlowUser> userInfos = userService.listFlowUser(userIds);
        Map<Long, FlowUser> userMap = userInfos.stream().collect(Collectors.toMap(FlowUser::getId, flowUser -> flowUser));
        records.forEach(e -> e.setUser(userMap.get(e.getUserId())));
        // isLike
        Set<Long> nodeIds = records.stream().map(NodeVO::getId).collect(Collectors.toSet());
        List<Liked> likeInfos = likedService.list(Wrappers.lambdaQuery(Liked.class).eq(Liked::getUserId, requestUserId).in(Liked::getTargetId, nodeIds));
        Map<Long, Boolean> likedMap = likeInfos.stream().collect(Collectors.toMap(Liked::getTargetId, e -> true));
        records.forEach(e -> e.setIsLike(likedMap.get(e.getId())));
        // isStar
        List<Star> starInfos = starService.list(Wrappers.lambdaQuery(Star.class).eq(Star::getUserId, requestUserId).in(Star::getTargetId, nodeIds));
        Map<Long, Boolean> starMap = starInfos.stream().collect(Collectors.toMap(Star::getTargetId, e -> true));
        records.forEach(e -> e.setIsStar(starMap.get(e.getId())));
        // ip置换归属地
        records.forEach(e -> {
            e.setPublishIp(NetUtils.getIPText(NetUtils.searchIP(e.getPublishIp())));
        });
        return nodeVOS;
    }

    @Override
    public NodeVO getNodeVO(Long nodeId, Long requestUserId) {
        var node = this.getById(nodeId);
        if (node == null){
            return null;
        }
        NodeVO nodeVO = node.convertVO();
        nodeVO.setUser(userService.getFlowUser(nodeVO.getUserId()));
        nodeVO.setEvent(eventService.getFlowEvent(nodeVO.getEventId()));
        nodeVO.setIsLike(likedService.count(Wrappers.lambdaQuery(Liked.class).eq(Liked::getUserId, requestUserId).eq(Liked::getTargetId, nodeVO.getId())) == 1 ? true : null);
        nodeVO.setIsStar(starService.count(Wrappers.lambdaQuery(Star.class).eq(Star::getUserId, requestUserId).eq(Star::getTargetId, nodeVO.getId())) == 1 ? true : null);
        // IP置换归属地
        nodeVO.setPublishIp(NetUtils.getIPText(NetUtils.searchIP(nodeVO.getPublishIp())));
        return nodeVO;
    }

    @Override
    public Boolean checkExist(Long targetId) {
        long count = this.count(Wrappers.lambdaQuery(Node.class).eq(Node::getId, targetId));
        return count != 0;
    }
}
