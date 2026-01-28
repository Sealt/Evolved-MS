package com.benin.evolved.message.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.benin.evolved.common.model.BaseResponse;
import com.benin.evolved.common.utils.ResultUtils;
import com.benin.evolved.common.utils.UserContext;
import com.benin.evolved.message.client.ActionClient;
import com.benin.evolved.message.client.PostClient;
import com.benin.evolved.message.client.UserClient;
import com.benin.evolved.message.model.dto.flow.FlowUser;
import com.benin.evolved.message.model.dto.notify.NotifyItem;
import com.benin.evolved.message.model.entity.*;
import com.benin.evolved.message.model.vo.action.CommentVO;
import com.benin.evolved.message.model.vo.notify.NotifyAllVO;
import com.benin.evolved.message.service.*;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
@RestController
@RequestMapping("/api/notify")
public class NotifyController {
    @Resource
    INotifyCommentService notifyCommentService;
    @Resource
    INotifyEventService notifyEventService;
    @Resource
    INotifyFollowService notifyFollowService;
    @Resource
    INotifyGainService notifyGainService;
    @Resource
    INotifyLikeService notifyLikeService;
    @Resource
    INotifyResourceService notifyResourceService;
    @Resource
    IMessageService messageService;
    @Resource
    IChatService chatService;
    @Resource
    UserClient userClient;
    @Resource
    ActionClient actionClient;
    @Resource
    PostClient postClient;


    @GetMapping("/getNotify")
    BaseResponse getNotify(@RequestParam int current,@RequestParam int size, HttpServletRequest request) {
        var opUserId = UserContext.getUserId();
        var notifyAllVO = new NotifyAllVO();
        // likes count
        QueryWrapper<NotifyLike> likeWrapper = new QueryWrapper<>();
        likeWrapper.eq("userId", opUserId).eq("isRead", 0);
        notifyAllVO.setLikes((int) notifyLikeService.count(likeWrapper));
        // gains count
        QueryWrapper<NotifyGain> gainWrapper = new QueryWrapper<>();
        gainWrapper.eq("userId", opUserId).eq("isRead", 0);
        notifyAllVO.setGains((int) notifyGainService.count(gainWrapper));
        // follow count
        QueryWrapper<NotifyFollow> followWrapper = new QueryWrapper<>();
        followWrapper.eq("userId", opUserId).eq("isRead", 0);
        notifyAllVO.setFollow((int) notifyFollowService.count(followWrapper));
        // chat count
        QueryWrapper<Message> chatWrapper = new QueryWrapper<>();
        chatWrapper.eq("toUid", opUserId).eq("isRead", 0);
        notifyAllVO.setChat((int) messageService.count(chatWrapper));
        // system (event/project 等更新提示
        if (current == 1) {
            ArrayList<NotifyItem> notifyItems = new ArrayList<>();
            var adminItem = new NotifyItem("systemNotify");
            var nodeCount = notifyEventService.count(Wrappers.lambdaQuery(NotifyEvent.class).eq(NotifyEvent::getUserId, opUserId).eq(NotifyEvent::getIsRead, 0));
            var resCount = notifyResourceService.count(Wrappers.lambdaQuery(NotifyResource.class).eq(NotifyResource::getUserId, opUserId).eq(NotifyResource::getIsRead, 0));
            adminItem.setCount((int) (nodeCount + resCount));
            if (adminItem.getCount() > 0) {
                adminItem.setContent("您有未读的节点或资源");
            }
            notifyItems.add(adminItem);
            notifyAllVO.setItems(notifyItems);
        }
        // comment
        Page<NotifyComment> notifyCommentPage = notifyCommentService.page(new Page<NotifyComment>(current,size),Wrappers.lambdaQuery(NotifyComment.class).eq(NotifyComment::getUserId, opUserId).orderByDesc(NotifyComment::getCreateTime));
        List<NotifyComment> list = notifyCommentPage.getRecords();
        if (!list.isEmpty()) {
            Set<Long> commentIds = list.stream().map(NotifyComment::getTargetId).collect(Collectors.toSet());
            List<Comment> commentList = actionClient.listComment(commentIds);
            List<CommentVO> collect = commentList.stream().map(Comment::convertVO).collect(Collectors.toList());
            // 写入FlowUser
            Set<Long> userIds = collect.stream().map(CommentVO::getUserId).collect(Collectors.toSet());
            var userInfos = userClient.listFlowUser(userIds);
            Map<Long, FlowUser> userMap = userInfos.stream().collect(Collectors.toMap(FlowUser::getId, flowUser -> flowUser));
            collect.forEach(e -> e.setUser(userMap.get(e.getUserId())));
            // comment 写入 notifyitem list
            Map<Long, CommentVO> commentMaps = collect.stream().collect(Collectors.toMap(CommentVO::getId, e -> e));
            list.forEach(e -> e.setComment(commentMaps.get(e.getTargetId())));
        }
        // 写入isRead
//        Map<Long,Boolean> readMaps = list.stream().collect(Collectors.toMap(NotifyComment::getTargetId,e-> e.getIsRead() != 0));
//        collect.forEach(e->e.setIsRead(readMaps.get(e.getId())));
        notifyCommentPage.setRecords(list);
        notifyAllVO.setComments(notifyCommentPage);

        return ResultUtils.success(notifyAllVO);
    }

    @GetMapping("/checkComment")
    BaseResponse checkComment(@RequestParam Long notifyId, HttpServletRequest request) {
        notifyCommentService.update(Wrappers.lambdaUpdate(NotifyComment.class).eq(NotifyComment::getId, notifyId).set(NotifyComment::getIsRead, 1));
        return ResultUtils.success(null);
    }

    @GetMapping("/getSubscribe")
    BaseResponse getSubscribe(HttpServletRequest request) {
        ArrayList objects = new ArrayList<>();
        var notifyEvents = notifyEventService.list(Wrappers.lambdaQuery(NotifyEvent.class).eq(NotifyEvent::getUserId, UserContext.getUserId()).orderByDesc(NotifyEvent::getCreateTime));
        notifyEvents.stream().map(e -> {
            e.setEventName(postClient.getOneEvent(e.getEventId()).getEventName());
            e.setContent(postClient.getOneNode(e.getNodeId()).getTitle());
            return e;
        }).forEach(objects::add);
        var notifyResources = notifyResourceService.list(Wrappers.lambdaQuery(NotifyResource.class).eq(NotifyResource::getUserId, UserContext.getUserId()).orderByDesc(NotifyResource::getCreateTime));
        notifyResources.stream().map(e -> {
            e.setProjectName(postClient.getOneProject(e.getProjectId()).getProjectName());
            e.setFileName(postClient.getOneFile(e.getResourceId()).getFileName());
            return e;
        }).forEach(objects::add);
        // 不同的对象但根据其CreateTime进行排序
        objects.sort(Comparator.comparing(o -> {
            if (o instanceof NotifyEvent) {
                return ((NotifyEvent) o).getCreateTime();
            } else {
                return ((NotifyResource) o).getCreateTime();
            }
        }).reversed());
        notifyEventService.update(Wrappers.lambdaUpdate(NotifyEvent.class).eq(NotifyEvent::getUserId, UserContext.getUserId()).set(NotifyEvent::getIsRead, 1));
        notifyResourceService.update(Wrappers.lambdaUpdate(NotifyResource.class).eq(NotifyResource::getUserId, UserContext.getUserId()).set(NotifyResource::getIsRead, 1));
        return ResultUtils.success(objects);
    }

    @GetMapping("/getLikesAndGains")
    BaseResponse getLikesAndGains(HttpServletRequest request) {
        var opUserId = UserContext.getUserId();
        List<NotifyLike> collect = notifyLikeService.list(Wrappers.lambdaQuery(NotifyLike.class).eq(NotifyLike::getUserId, opUserId).orderByDesc(NotifyLike::getCreateTime));
        if (!collect.isEmpty()) {
            // 写入FlowUser
            Set<Long> userIds = collect.stream().map(NotifyLike::getFromId).collect(Collectors.toSet());
            var userInfos = userClient.listFlowUser(userIds);
            Map<Long, FlowUser> userMap = userInfos.stream().collect(Collectors.toMap(FlowUser::getId, flowUser -> flowUser));
            collect.forEach(e -> e.setUser(userMap.get(e.getFromId())));
            // 写入detail TODO
            // 更新已读
            notifyLikeService.update(Wrappers.lambdaUpdate(NotifyLike.class).set(NotifyLike::getIsRead, 1));
        }
        return ResultUtils.success(collect);
    }

    @GetMapping("/getFans")
    BaseResponse getFans(HttpServletRequest request) {
        var opUserId = UserContext.getUserId();
        var collect = notifyFollowService.list(Wrappers.lambdaQuery(NotifyFollow.class).eq(NotifyFollow::getUserId, opUserId).orderByDesc(NotifyFollow::getCreateTime));
        if (!collect.isEmpty()) {
            // 写入FlowUser
            Set<Long> userIds = collect.stream().map(NotifyFollow::getFromId).collect(Collectors.toSet());
            var userInfos = userClient.listFlowUser(userIds);
            Map<Long, FlowUser> userMap = userInfos.stream().collect(Collectors.toMap(FlowUser::getId, flowUser -> flowUser));
            collect.forEach(e -> e.setUser(userMap.get(e.getFromId())));

            notifyFollowService.update(Wrappers.lambdaUpdate(NotifyFollow.class).set(NotifyFollow::getIsRead, 1));
        }
        return ResultUtils.success(collect);
    }

    @GetMapping("/getChats")
    BaseResponse getChats(HttpServletRequest request) {
        var userId = UserContext.getUserId();
        var collect = chatService.list(Wrappers.lambdaQuery(Chat.class).eq(Chat::getToUid, userId).or().eq(Chat::getFromUid, userId).orderByDesc(Chat::getUpdateTime));
        if (!collect.isEmpty()) {
            // 写入FlowUser
            Set<Long> toIds = collect.stream().map(Chat::getToUid).collect(Collectors.toSet());
            var toUsers = userClient.listFlowUser(toIds);
            Map<Long, FlowUser> toMap = toUsers.stream().collect(Collectors.toMap(FlowUser::getId, flowUser -> flowUser));
            collect.forEach(e -> e.setToUser(toMap.get(e.getToUid())));
            // 写入FlowUser
            Set<Long> fromIds = collect.stream().map(Chat::getFromUid).collect(Collectors.toSet());
            var fromUsers = userClient.listFlowUser(fromIds);
            Map<Long, FlowUser> fromMap = fromUsers.stream().collect(Collectors.toMap(FlowUser::getId, flowUser -> flowUser));
            collect.forEach(e -> e.setFromUser(fromMap.get(e.getFromUid())));
            // count
            Set<Long> chatIds = collect.stream().map(Chat::getId).collect(Collectors.toSet());
            Map<Long, Integer> countMaps = new HashMap<>();
            for (Long chatId : chatIds) {
                countMaps.put(chatId, (int) messageService.count(Wrappers.lambdaQuery(Message.class).eq(Message::getChatId, chatId).eq(Message::getToUid, userId).eq(Message::getIsRead, 0)));
            }
            collect.forEach(e -> e.setUnReadCount(countMaps.get(e.getId())));
        }

        return ResultUtils.success(collect);
    }

    @GetMapping("/getChat")
    BaseResponse getChat(@RequestParam Long targetUid, HttpServletRequest request) {
        var userId = UserContext.getUserId();
        var data = chatService.getOne(Wrappers.lambdaQuery(Chat.class).eq(Chat::getFromUid, userId).eq(Chat::getToUid, targetUid).or().eq(Chat::getFromUid, targetUid).eq(Chat::getToUid, userId));
        if (data == null)
            return ResultUtils.success(Collections.emptyList());
        // 写入FlowUser
        data.setToUser(userClient.getFlowUser(data.getToUid()));
        // 写入FlowUser
        data.setFromUser(userClient.getFlowUser(data.getFromUid()));
        return ResultUtils.success(data);
    }

    @GetMapping("/getMessages")
    BaseResponse getMessages(@RequestParam Long targetUid, HttpServletRequest request) {
        var userId = UserContext.getUserId();
        var data = messageService.list(Wrappers.lambdaQuery(Message.class).orderByAsc(Message::getCreateTime).eq(Message::getFromUid, userId).eq(Message::getToUid, targetUid).or().eq(Message::getFromUid, targetUid).eq(Message::getToUid, userId));
        if (data.isEmpty())
            return ResultUtils.success(Collections.emptyList());
        var mIds = data.stream().map(Message::getId).collect(Collectors.toSet());
        messageService.update(Wrappers.lambdaUpdate(Message.class).in(Message::getId, mIds).eq(Message::getToUid, userId).set(Message::getIsRead, 1));
        return ResultUtils.success(data);
    }

}
