package com.benin.evolved.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.benin.evolved.common.BaseResponse;
import com.benin.evolved.common.ResultUtils;
import com.benin.evolved.constant.FileConstant;
import com.benin.evolved.model.dto.flow.FlowEvent;
import com.benin.evolved.model.dto.flow.FlowUser;
import com.benin.evolved.model.entity.*;
import com.benin.evolved.model.vo.flow.NodeVO;
import com.benin.evolved.service.*;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Author Benin
 * @Description
 * @Since 2024/3/26 19:32
 */
@RestController
@RequestMapping("/api/event")
public class EventController {

    @Resource
    IEventService eventService;
    @Resource
    IEventLargeService eventLargeService;
    @Resource
    INodeService nodeService;
    @Resource
    IUserService userService;
    @Resource
    IUserEventService userEventService;
    @Resource
    IHotPointService hotPointService;

    @GetMapping("/getFollowByUser")
    BaseResponse getFollowByUser(HttpServletRequest httpServletRequest) {
        var opUser = userService.getLoginUser(httpServletRequest).getId();
        var data = userEventService.list(Wrappers.lambdaQuery(UserEvent.class).eq(UserEvent::getUserId, opUser).last("limit 4"));
        if (data.isEmpty())
            return ResultUtils.success(null);
        var eventData = eventService.list(Wrappers.lambdaQuery(Event.class).in(Event::getId, data.stream().map(UserEvent::getEventId).collect(Collectors.toSet())));
        return ResultUtils.success(eventData);
    }
    // GetHotEvents
    @GetMapping("/getHotEvents")
    BaseResponse getHotEvents() {
        var newest = hotPointService.getOne(Wrappers.lambdaQuery(HotPoint.class).orderByDesc(HotPoint::getBatchTime).last("limit 1")).getBatchTime();
        var events = hotPointService.list(Wrappers.lambdaQuery(HotPoint.class).eq(HotPoint::getBatchTime, newest).eq(HotPoint::getTyped,2).orderByDesc(HotPoint::getSort).last("limit 8")).stream().map(e -> {
            var event = eventService.getById(e.getTargetId());
            e.setTitle(event.getEventName());
            e.setIcon(event.getIcon());
            return e;
        }).collect(Collectors.toList());
        return ResultUtils.success(events);
    }
    @GetMapping("/getSortCard")
    BaseResponse getSortCard() {
        // list event_large
        var larges = eventLargeService.list(Wrappers.lambdaQuery(EventLarge.class).orderByAsc(EventLarge::getSort).last("limit 9"));
        EventLarge eventLarge = new EventLarge();
        eventLarge.setLargeName("全部");
        eventLarge.setId(0);
        eventLarge.setIcon(FileConstant.getFileHost()+ "/res/event_large_all.jpg");
        larges.add(eventLarge);
        return ResultUtils.success(larges);
    }

    @GetMapping("/getNewEvents")
    BaseResponse getNewEvents() {
        // list newset event
        var events = eventService.list(Wrappers.lambdaQuery(Event.class).orderByDesc(Event::getCreateTime).last("limit 5"));
        return ResultUtils.success(events);
    }

    @GetMapping("/getNewNodes")
    BaseResponse getNewNodes() {
        // list newest node
        var nodes = nodeService.list(Wrappers.lambdaQuery(Node.class).orderByDesc(Node::getPublishTime).last("limit 5"));
        // convert to nodeVO
        var nodeVOs = nodes.stream().map(Node::convertVO).toList();
        // flowEvent
        Set<Long> eventIds = nodeVOs.stream().map(NodeVO::getEventId).collect(Collectors.toSet());
        List<FlowEvent> eventInfos = eventService.listFlowEvent(eventIds);
        Map<Long, FlowEvent> eventMap = eventInfos.stream().collect(Collectors.toMap(FlowEvent::getId, flowEvent -> flowEvent));
        nodeVOs.forEach(e -> e.setEvent(eventMap.get(e.getEventId())));

        return ResultUtils.success(nodeVOs);
    }

    @GetMapping("/getSorts")
    BaseResponse getSorts() {
        var larges = eventLargeService.list(Wrappers.lambdaQuery(EventLarge.class).orderByAsc(EventLarge::getSort));
        return ResultUtils.success(larges);
    }

    @GetMapping("/getEvents")
    BaseResponse getEvents(@RequestParam int largeId, HttpServletRequest httpServletRequest) {
        var data = eventService.list(Wrappers.lambdaQuery(Event.class).eq(Event::getLargeId, largeId));
        if (!data.isEmpty()) {
            Set<Long> eventIds = data.stream().map(Event::getId).collect(Collectors.toSet());
            List<UserEvent> userEvents = userEventService.list(Wrappers.lambdaQuery(UserEvent.class).in(UserEvent::getEventId, eventIds).eq(UserEvent::getUserId, userService.getLoginUser(httpServletRequest).getId()));
            Map<Long, Boolean> followMaps = userEvents.stream().collect(Collectors.toMap(UserEvent::getEventId, e -> true));
            data.forEach(e -> {
                if (followMaps.get(e.getId()) != null)
                    e.setIsFollow(true);
            });
        }

        return ResultUtils.success(data);
    }

    @GetMapping("/getEvent")
    BaseResponse getEvent(@RequestParam Long eventId, HttpServletRequest httpServletRequest) {
        var data = eventService.getById(eventId);
        if (data != null) {
            data.setIsFollow(userEventService.count(Wrappers.lambdaQuery(UserEvent.class).eq(UserEvent::getEventId, eventId).eq(UserEvent::getUserId, userService.getLoginUser(httpServletRequest).getId())) != 0 ? true : null);
            data.setFollowCount((int) userEventService.count(Wrappers.lambdaQuery(UserEvent.class).eq(UserEvent::getEventId, eventId)));
        }
        return ResultUtils.success(data);
    }

    @GetMapping("/getNodes")
    BaseResponse getNodes(@RequestParam Long eventId, @RequestParam int current, @RequestParam int size, HttpServletRequest httpServletRequest) {
        var data = nodeService.listNodeVO(new Page<Node>(current,size), Wrappers.lambdaQuery(Node.class).eq(Node::getEventId,eventId).orderByDesc(Node::getStartTime), userService.getLoginUser(httpServletRequest).getId());
        return ResultUtils.success(data);
    }

    @GetMapping("/getNode")
    BaseResponse getNode(@RequestParam Long nodeId, HttpServletRequest httpServletRequest) {

        return ResultUtils.success(nodeService.getNodeVO(nodeId, userService.getLoginUser(httpServletRequest).getId()));
    }
}
