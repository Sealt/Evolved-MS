package com.benin.evolved.post.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.benin.evolved.common.utils.NetUtils;
import com.benin.evolved.post.client.UserClient;
import com.benin.evolved.post.mapper.InfoMapper;
import com.benin.evolved.post.model.dto.ActionData;
import com.benin.evolved.post.model.dto.flow.FlowEvent;
import com.benin.evolved.post.model.dto.flow.FlowUser;
import com.benin.evolved.post.model.entity.Info;
import com.benin.evolved.post.model.vo.flow.InfoVO;
import com.benin.evolved.post.service.*;
import jakarta.annotation.Resource;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
@Service
public class InfoServiceImpl extends ServiceImpl<InfoMapper, Info> implements IInfoService {

    @Resource
    IEventService eventService;
    @Resource
    UserClient userClient;
//    @Resource
//    ILikedService likedService;
//    @Resource
//    IStarService starService; TODO

    @Override
    public Page<InfoVO> getInfoFlow(Page<Info> page, LambdaQueryWrapper<Info> queryWrapper, Long requestUserId) {
        // 拿到基础InfoVO列表
        Page<Info> infos = this.page(page, queryWrapper);
        if (infos.getTotal() == 0 && page.getRecords().isEmpty())
        {
            return new Page<InfoVO>(0,-1);
        }
        Page<InfoVO> infoVOS = (Page<InfoVO>) infos.convert(Info::convertVO);
        // 取出userId置换用户数据
        var records = infoVOS.getRecords();
        Set<Long> userIds = records.stream().map(InfoVO::getUserId).collect(Collectors.toSet());
        List<FlowUser> userInfos = userClient.listFlowUser(userIds);
        Map<Long, FlowUser> userMap = userInfos.stream().collect(Collectors.toMap(FlowUser::getId, flowUser -> flowUser));
        records.forEach(e -> e.setUser(userMap.get(e.getUserId())));
        // 取出eventId置换事件数据
        Set<Long> eventIds = records.stream().map(InfoVO::getEventId).collect(Collectors.toSet());
        List<FlowEvent> eventInfos = eventService.listFlowEvent(eventIds);
        Map<Long, FlowEvent> eventMap = eventInfos.stream().collect(Collectors.toMap(FlowEvent::getId, flowEvent -> flowEvent));
        records.forEach(e -> e.setEvent(eventMap.get(e.getEventId())));
//        // isLike TODO 远程调用
//        Set<Long> infoIds = records.stream().map(InfoVO::getId).collect(Collectors.toSet());
//        List<Liked> likeInfos = likedService.list(Wrappers.lambdaQuery(Liked.class).eq(Liked::getUserId, requestUserId).in(Liked::getTargetId, infoIds));
//        Map<Long, Boolean> likedMap = likeInfos.stream().collect(Collectors.toMap(Liked::getTargetId, e -> true));
//        records.forEach(e -> e.setIsLike(likedMap.get(e.getId())));
//        // isStar
//        List<Star> starInfos = starService.list(Wrappers.lambdaQuery(Star.class).eq(Star::getUserId, requestUserId).in(Star::getTargetId, infoIds));
//        Map<Long, Boolean> starMap = starInfos.stream().collect(Collectors.toMap(Star::getTargetId, e -> true));
//        records.forEach(e -> e.setIsStar(starMap.get(e.getId())));
        // IP置换归属地
        records.forEach(e -> {
            e.setPublishIp(NetUtils.getIPText(NetUtils.searchIP(e.getPublishIp())));
        });
        // 最终数据组装
        infoVOS.setRecords(records);
        return infoVOS;
    }

    @Override
    public InfoVO getInfoVO(Long targetId, Long requestUserId) {
        // 取得单条数据并转换为VO
        var info = this.getById(targetId);
        var infoVO = info.convertVO();
        // 取userId读取user写入
        infoVO.setUser(userClient.getFlowUser(infoVO.getUserId()));
        // 取eventId读取event写入
        infoVO.setEvent(eventService.getFlowEvent(infoVO.getEventId()));
        // isLike TODO 调用
//        infoVO.setIsLike(likedService.count(Wrappers.lambdaQuery(Liked.class).eq(Liked::getUserId, requestUserId).eq(Liked::getTargetId, infoVO.getId())) == 1 ? true : null);
        // isStar
//        infoVO.setIsStar(starService.count(Wrappers.lambdaQuery(Star.class).eq(Star::getUserId, requestUserId).eq(Star::getTargetId, infoVO.getId())) == 1 ? true : null);
        // IP置换归属地
        infoVO.setPublishIp(NetUtils.getIPText(NetUtils.searchIP(infoVO.getPublishIp())));
        return infoVO;
    }


    @Override
    public Boolean checkExist(Long targetId, int type) {
        long count = this.count(Wrappers.lambdaQuery(Info.class).eq(Info::getId, targetId).eq(Info::getTyped, type));
        return count != 0;
    }

//    @Override TODO 改到action
//    public List<ActionData> listActionData() {
//        return baseMapper.listInfoActionData();
//    }
}
