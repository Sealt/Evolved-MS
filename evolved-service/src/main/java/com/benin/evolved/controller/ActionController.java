package com.benin.evolved.controller;

import co.elastic.clients.elasticsearch._types.query_dsl.Like;
import co.elastic.clients.elasticsearch.nodes.Http;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.benin.evolved.annotation.AuthCheck;
import com.benin.evolved.common.BaseResponse;
import com.benin.evolved.common.ErrorCode;
import com.benin.evolved.common.ResultUtils;
import com.benin.evolved.exception.BusinessException;
import com.benin.evolved.model.dto.action.CommentDTO;
import com.benin.evolved.model.dto.action.NodeTargetIds;
import com.benin.evolved.model.dto.flow.FlowUser;
import com.benin.evolved.model.entity.*;
import com.benin.evolved.model.vo.action.CommentVO;
import com.benin.evolved.model.vo.flow.InfoVO;
import com.benin.evolved.netty.MsgActionEnum;
import com.benin.evolved.netty.NotifyHandler;
import com.benin.evolved.netty.UserChannelRelation;
import com.benin.evolved.service.*;
import com.benin.evolved.utils.NetUtils;
import com.benin.evolved.utils.OMUtil;
import com.benin.evolved.websocket.WebSocketServer;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.web.HttpRequestHandler;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author Benin
 * @Description
 * @Since 2024/3/26 19:27
 */
@RestController
@RequestMapping("/api/action")
public class ActionController {
    @jakarta.annotation.Resource
    ICommentService commentService;
    @jakarta.annotation.Resource
    IUserService userService;
    @jakarta.annotation.Resource
    IInfoService infoService;
    @jakarta.annotation.Resource
    IResourceService resourceService;
    @jakarta.annotation.Resource
    INodeService nodeService;
    @jakarta.annotation.Resource
    ILikedService likedService;
    @jakarta.annotation.Resource
    IUserFollowService userFollowService;
    @jakarta.annotation.Resource
    IUserEventService userEventService;
    @jakarta.annotation.Resource
    IUserProjectService userProjectService;
    @jakarta.annotation.Resource
    INotifyLikeService notifyLikeService;
    @jakarta.annotation.Resource
    INotifyCommentService notifyCommentService;
    @jakarta.annotation.Resource
    INotifyFollowService notifyFollowService;
    @jakarta.annotation.Resource
    private INotifyResourceService notifyResourceService; // 项目资料库加入新资料
    @jakarta.annotation.Resource
    private WebSocketServer webSocketServer;
    @jakarta.annotation.Resource
    private IFileService fileService;
    @jakarta.annotation.Resource
    private IStarService starService;
    @jakarta.annotation.Resource
    private IEventService eventService;
    @jakarta.annotation.Resource
    private IProjectService projectService;

    @GetMapping("/like")
    BaseResponse like(@RequestParam Long targetId, @RequestParam int typed, HttpServletRequest httpServletRequest) {
        var isExist = likedService.count(Wrappers.lambdaQuery(Liked.class).eq(Liked::getTargetId, targetId).eq(Liked::getUserId, userService.getLoginUser(httpServletRequest).getId()));
        if (isExist != 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR);
        }
        // 校验参数合理性
        if (typed == 0 || typed == 1) {
            if (!infoService.checkExist(targetId, typed)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 3) {
            if (!nodeService.checkExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 5) {
            if (!resourceService.checkExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 6) {
            if (!commentService.checkExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        var opUserId = userService.getLoginUser(httpServletRequest).getId();
        Liked liked = new Liked();
        liked.setUserId(opUserId);
        liked.setTargetId(targetId);
        liked.setTyped(typed);
        likedService.save(liked);

        // notify

        NotifyLike notifyLike = new NotifyLike();
        notifyLike.setTyped(typed);
        notifyLike.setTargetId(targetId);
        notifyLike.setFromId(opUserId);

        if (typed == 0 || typed == 1) {
            Info info = infoService.getOne(Wrappers.lambdaQuery(Info.class).select(Info::getId, Info::getUserId, Info::getLikeCount).eq(Info::getId, targetId));
            int likeCount = info.getLikeCount();
            notifyLike.setUserId(info.getUserId());
            if (!Objects.equals(notifyLike.getUserId(), notifyLike.getFromId())) {
                notifyLikeService.save(notifyLike);
            }
            infoService.update(Wrappers.lambdaUpdate(Info.class).eq(Info::getId, targetId).set(Info::getLikeCount, likeCount + 1));

            var userChannel = UserChannelRelation.get(info.getUserId());
            if (userChannel != null) {
                webSocketServer.sendMessage(MsgActionEnum.BUSINESS.type, "SERVER", NotifyHandler.createNotifyMsgBody("1"), userChannel);
            }
            return ResultUtils.success(likeCount + 1);
        } else if (typed == 3) {
            Node node = nodeService.getOne(Wrappers.lambdaQuery(Node.class).select(Node::getId, Node::getUserId, Node::getLikeCount).eq(Node::getId, targetId));
            int likeCount = node.getLikeCount();
            notifyLike.setUserId(node.getUserId());
            if (!Objects.equals(notifyLike.getUserId(), notifyLike.getFromId())) {
                notifyLikeService.save(notifyLike);
            }
            nodeService.update(Wrappers.lambdaUpdate(Node.class).eq(Node::getId, targetId).set(Node::getLikeCount, likeCount + 1));

            var userChannel = UserChannelRelation.get(node.getUserId());
            if (userChannel != null) {
                webSocketServer.sendMessage(MsgActionEnum.BUSINESS.type, "SERVER", NotifyHandler.createNotifyMsgBody("1"), userChannel);
            }
            return ResultUtils.success(likeCount + 1);
        } else if (typed == 5) {
            Resource resource = resourceService.getOne(Wrappers.lambdaQuery(Resource.class).select(Resource::getId, Resource::getUserId, Resource::getLikeCount).eq(Resource::getId, targetId));
            int likeCount = resource.getLikeCount();
            notifyLike.setUserId(resource.getUserId());
            if (!Objects.equals(notifyLike.getUserId(), notifyLike.getFromId())) {
                notifyLikeService.save(notifyLike);
            }
            resourceService.update(Wrappers.lambdaUpdate(Resource.class).eq(Resource::getId, targetId).set(Resource::getLikeCount, likeCount + 1));

            var userChannel = UserChannelRelation.get(resource.getUserId());
            if (userChannel != null) {
                webSocketServer.sendMessage(MsgActionEnum.BUSINESS.type, "SERVER", NotifyHandler.createNotifyMsgBody("1"), userChannel);
            }
            return ResultUtils.success(likeCount + 1);
        } else if (typed == 6) {
            Comment comment = commentService.getOne(Wrappers.lambdaQuery(Comment.class).select(Comment::getId, Comment::getUserId, Comment::getLikeCount).eq(Comment::getId, targetId));
            int likeCount = comment.getLikeCount();
            notifyLike.setUserId(comment.getUserId());
            if (!Objects.equals(notifyLike.getUserId(), notifyLike.getFromId())) {
                notifyLikeService.save(notifyLike);
            }
            commentService.update(Wrappers.lambdaUpdate(Comment.class).eq(Comment::getId, targetId).set(Comment::getLikeCount, likeCount + 1));

            var userChannel = UserChannelRelation.get(comment.getUserId());
            if (userChannel != null) {
                webSocketServer.sendMessage(MsgActionEnum.BUSINESS.type, "SERVER", NotifyHandler.createNotifyMsgBody("1"), userChannel);
            }

            return ResultUtils.success(likeCount + 1);
        } else {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
    }

    @GetMapping("/unLike")
    BaseResponse unLike(@RequestParam Long targetId, @RequestParam int typed, HttpServletRequest httpServletRequest) {
        // 校验参数合理性
        if (typed == 0 || typed == 1) {
            if (!infoService.checkExist(targetId, typed)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 3) {
            if (!nodeService.checkExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 5) {
            if (!resourceService.checkExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 6) {
            if (!commentService.checkExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        var opUserId = userService.getLoginUser(httpServletRequest).getId();
        var isRemoved = likedService.remove(Wrappers.lambdaQuery(Liked.class).eq(Liked::getTargetId, targetId).eq(Liked::getUserId, opUserId));
        if (!isRemoved) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR);
        }

        if (typed == 0 || typed == 1) {
            int likeCount = infoService.getOne(Wrappers.lambdaQuery(Info.class).select(Info::getLikeCount).eq(Info::getId, targetId)).getLikeCount();
            notifyLikeService.remove(Wrappers.lambdaQuery(NotifyLike.class).eq(NotifyLike::getTargetId, targetId).eq(NotifyLike::getFromId, opUserId));
            infoService.update(Wrappers.lambdaUpdate(Info.class).eq(Info::getId, targetId).set(Info::getLikeCount, likeCount - 1));
            return ResultUtils.success(likeCount - 1);
        }
        if (typed == 3) {
            int likeCount = nodeService.getOne(Wrappers.lambdaQuery(Node.class).select(Node::getLikeCount).eq(Node::getId, targetId)).getLikeCount();
            notifyLikeService.remove(Wrappers.lambdaQuery(NotifyLike.class).eq(NotifyLike::getTargetId, targetId).eq(NotifyLike::getFromId, opUserId));
            nodeService.update(Wrappers.lambdaUpdate(Node.class).eq(Node::getId, targetId).set(Node::getLikeCount, likeCount - 1));
            return ResultUtils.success(likeCount - 1);
        }
        if (typed == 5) {
            int likeCount = resourceService.getOne(Wrappers.lambdaQuery(Resource.class).select(Resource::getLikeCount).eq(Resource::getId, targetId)).getLikeCount();
            notifyLikeService.remove(Wrappers.lambdaQuery(NotifyLike.class).eq(NotifyLike::getTargetId, targetId).eq(NotifyLike::getFromId, opUserId));
            resourceService.update(Wrappers.lambdaUpdate(Resource.class).eq(Resource::getId, targetId).set(Resource::getLikeCount, likeCount - 1));
            return ResultUtils.success(likeCount - 1);
        }
        if (typed == 6) {
            int likeCount = commentService.getOne(Wrappers.lambdaQuery(Comment.class).select(Comment::getLikeCount).eq(Comment::getId, targetId)).getLikeCount();
            notifyLikeService.remove(Wrappers.lambdaQuery(NotifyLike.class).eq(NotifyLike::getTargetId, targetId).eq(NotifyLike::getFromId, opUserId));
            commentService.update(Wrappers.lambdaUpdate(Comment.class).eq(Comment::getId, targetId).set(Comment::getLikeCount, likeCount - 1));
            return ResultUtils.success(likeCount - 1);
        }
        throw new BusinessException(ErrorCode.PARAMS_ERROR);
    }

    @GetMapping("/gain")
    BaseResponse gain(@RequestParam Long fileId) {
        fileService.update(Wrappers.lambdaUpdate(File.class).eq(File::getId, fileId).setSql("gainCount = gainCount + 1"));
        return ResultUtils.success(null);
    }

    @PostMapping("/comment")
    @AuthCheck(mustPermission = "comment")
    BaseResponse comment(@RequestBody CommentDTO commentDTO, HttpServletRequest httpServletRequest) {
        Comment comment = new Comment();
        BeanUtils.copyProperties(commentDTO, comment);
        comment.setCommentIp(NetUtils.getIpAddress(httpServletRequest));
        commentService.save(comment);

        NotifyComment notifyComment = new NotifyComment();
        notifyComment.setTargetId(comment.getId());
        // 为目标模型回复计数+1
        if (commentDTO.getTargetType() == 0 || commentDTO.getTargetType() == 1) {
            notifyComment.setTyped(commentDTO.getTargetType());
            var targetInfo = infoService.getOne(Wrappers.lambdaQuery(Info.class).select(Info::getId, Info::getUserId, Info::getCommentCount).eq(Info::getId, commentDTO.getTargetId()));
            notifyComment.setUserId(targetInfo.getUserId());
            infoService.update(Wrappers.lambdaUpdate(Info.class).set(Info::getCommentCount, targetInfo.getCommentCount() + 1).eq(Info::getId, commentDTO.getTargetId()));
        }
        if (commentDTO.getTargetType() == 3) {
            notifyComment.setTyped(commentDTO.getTargetType());
            var targetNode = nodeService.getOne(Wrappers.lambdaQuery(Node.class).select(Node::getId, Node::getUserId, Node::getCommentCount).eq(Node::getId, commentDTO.getTargetId()));
            notifyComment.setUserId(targetNode.getUserId());
            nodeService.update(Wrappers.lambdaUpdate(Node.class).set(Node::getCommentCount, targetNode.getCommentCount() + 1).eq(Node::getId, commentDTO.getTargetId()));
        }
        if (commentDTO.getTargetType() == 5) {
            notifyComment.setTyped(commentDTO.getTargetType());
            var targetRes = resourceService.getOne(Wrappers.lambdaQuery(Resource.class).select(Resource::getId, Resource::getUserId, Resource::getCommentCount).eq(Resource::getId, commentDTO.getTargetId()));
            notifyComment.setUserId(targetRes.getUserId());
            resourceService.update(Wrappers.lambdaUpdate(Resource.class).set(Resource::getCommentCount, targetRes.getCommentCount() + 1).eq(Resource::getId, commentDTO.getTargetId()));
        }

        // 回复他人回复的话计数+1
        if (commentDTO.getReplyCommentId() != null) {
            notifyComment.setTyped(6);
            notifyComment.setUserId(commentDTO.getReplyUserId());
            if (commentDTO.getRealCommentId() != null) { // realreply 是给楼中楼回复的
                var realReply = commentService.getOne(Wrappers.lambdaQuery(Comment.class).eq(Comment::getId, commentDTO.getRealCommentId()));
                realReply.setReplyCount(realReply.getReplyCount() + 1);
                commentService.updateById(realReply);
            } else {
                var replyFor = commentService.getOne(Wrappers.lambdaQuery(Comment.class).eq(Comment::getId, commentDTO.getReplyCommentId()));
                replyFor.setReplyCount(replyFor.getReplyCount() + 1);
                commentService.updateById(replyFor);
            }
        }
        // notify
        notifyComment.setFromId(userService.getLoginUser(httpServletRequest).getId());
        if (!Objects.equals(notifyComment.getUserId(), notifyComment.getFromId())) {
            notifyCommentService.save(notifyComment);
        }

        var userChannel = UserChannelRelation.get(notifyComment.getUserId());
        if (userChannel != null) {
            webSocketServer.sendMessage(MsgActionEnum.BUSINESS.type, "SERVER", NotifyHandler.createNotifyMsgBody("2"), userChannel);
        }
        // return commentVO
        if (comment.getReplyCommentId() == null){
            CommentVO commentVO = commentService.getOne(Wrappers.lambdaQuery(Comment.class).eq(Comment::getId,comment.getId())).convertVO();
            commentVO.setUser(userService.getFlowUser(commentVO.getUserId()));
            return ResultUtils.success(commentVO);
        } else {
            Comment fatherComment = commentService.getOne(Wrappers.lambdaQuery(Comment.class).eq(Comment::getId, comment.getReplyCommentId()));
            CommentVO commentVO = fatherComment.convertVO();
            commentVO.setUser(userService.getFlowUser(commentVO.getUserId()));
            commentVO.setReplyUser(userService.getFlowUser(commentVO.getReplyUserId()));
            commentVO.setIsLike(likedService.count(Wrappers.lambdaQuery(Liked.class).eq(Liked::getTargetId, commentVO.getId()).eq(Liked::getUserId, userService.getLoginUser(httpServletRequest).getId())) != 0 ? true : null);
            var commentSon = commentService.list(Wrappers.lambdaQuery(Comment.class).eq(Comment::getReplyCommentId, commentVO.getId()));
            var commentSonVO = new ArrayList<CommentVO>();
            for (Comment com : commentSon) {
                var comVO = com.convertVO();
                var userInfo = userService.getFlowUser(comVO.getUserId());
                comVO.setUser(userInfo);
                if (comVO.getReplyUserId() != null) {
                    var replyInfo = userService.getFlowUser(comVO.getReplyUserId());
                    comVO.setReplyUser(replyInfo);
                }
                comVO.setIsLike(likedService.count(Wrappers.lambdaQuery(Liked.class).eq(Liked::getTargetId, comVO.getId()).eq(Liked::getUserId, userService.getLoginUser(httpServletRequest).getId())) != 0 ? true : null);
                commentSonVO.add(comVO);
            }
            commentVO.setComment(commentSonVO);

            return ResultUtils.success(commentVO);
        }

    }

    @GetMapping("/getComment")
    BaseResponse getComment(@RequestParam int current, @RequestParam int size, @RequestParam Long targetId, HttpServletRequest httpServletRequest) {
        var data = commentService.page(new Page<Comment>(current, size), Wrappers.lambdaQuery(Comment.class).eq(Comment::getTargetId, targetId).isNull(Comment::getReplyCommentId).orderByDesc(Comment::getLikeCount).orderByDesc(Comment::getCommentTime));
        if (data.getRecords().isEmpty()) {
            return ResultUtils.success(data);
        }
        var commentVOPage = data.convert(Comment::convertVO);
        // 写入FlowUser
        var records = commentVOPage.getRecords();
        Set<Long> userIds = records.stream().map(CommentVO::getUserId).collect(Collectors.toSet());
        var userInfos = userService.listFlowUser(userIds);
        Map<Long, FlowUser> userMap = userInfos.stream().collect(Collectors.toMap(FlowUser::getId, flowUser -> flowUser));
        records.forEach(e -> e.setUser(userMap.get(e.getUserId())));
        // 写入楼中楼回复
        Set<Long> commentIds = records.stream().map(CommentVO::getId).collect(Collectors.toSet());

        ArrayList<ArrayList<CommentVO>> commentSonLists = new ArrayList<>();
        for (Long commentId : commentIds) {
            var commentSon = commentService.list(Wrappers.lambdaQuery(Comment.class).eq(Comment::getReplyCommentId, commentId));
            var commentSonVO = new ArrayList<CommentVO>();
            for (Comment comment : commentSon) {
                var commentVO = comment.convertVO();
                var userInfo = userService.getFlowUser(commentVO.getUserId());
                commentVO.setUser(userInfo);
                if (commentVO.getReplyUserId() != null) {
                    var replyInfo = userService.getFlowUser(commentVO.getReplyUserId());
                    commentVO.setReplyUser(replyInfo);
                }
                commentVO.setIsLike(likedService.count(Wrappers.lambdaQuery(Liked.class).eq(Liked::getTargetId, commentVO.getId()).eq(Liked::getUserId, userService.getLoginUser(httpServletRequest).getId())) != 0 ? true : null);
                commentSonVO.add(commentVO);
            }
            commentSonLists.add(commentSonVO);
        }

        Map<Long, ArrayList<CommentVO>> commentMap = new HashMap<>();
        for (ArrayList<CommentVO> commentSonList : commentSonLists) {
            if (!commentSonList.isEmpty()) {
                commentMap.put(commentSonList.get(0).getReplyCommentId(), commentSonList);
            }
        }

        records.forEach(e -> e.setComment(commentMap.get(e.getId())));
        // isLike
        List<Liked> likeInfos = likedService.list(Wrappers.lambdaQuery(Liked.class).eq(Liked::getUserId, userService.getLoginUser(httpServletRequest).getId()).in(Liked::getTargetId, commentIds));
        Map<Long, Boolean> likedMap = likeInfos.stream().collect(Collectors.toMap(Liked::getTargetId, e -> true));
        records.forEach(e -> e.setIsLike(likedMap.get(e.getId())));
        // IP归属地
        records.forEach(e -> {
            e.setCommentIp(NetUtils.getIPText(NetUtils.searchIP(e.getCommentIp())));
        });
        return ResultUtils.success(commentVOPage);
    }

    @GetMapping("/delComment")
    BaseResponse delComment() {
        return ResultUtils.success(null);
    }

    @GetMapping("/star")
    BaseResponse star(@RequestParam Long targetId, @RequestParam int typed, HttpServletRequest httpServletRequest) {
        // 校验参数合理性
        if (typed == 0 || typed == 1) {
            if (!infoService.checkExist(targetId, typed)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 3) {
            if (!nodeService.checkExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 5) {
            if (!resourceService.checkExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        // 重复收藏校验
        var isExist = starService.count(Wrappers.lambdaQuery(Star.class).eq(Star::getTargetId, targetId).eq(Star::getUserId, userService.getLoginUser(httpServletRequest).getId()));
        if (isExist != 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR);
        }
        var opUserId = userService.getLoginUser(httpServletRequest).getId();
        Star star = new Star();
        star.setUserId(opUserId);
        star.setTargetId(targetId);
        star.setTyped(typed);
        starService.save(star);
        // update count and return count
        if (typed == 0 || typed == 1) {
            infoService.update(Wrappers.lambdaUpdate(Info.class).eq(Info::getId, targetId).setSql("starCount = starCount + 1"));
            return ResultUtils.success(infoService.getOne(Wrappers.lambdaQuery(Info.class).select(Info::getStarCount).eq(Info::getId, targetId)).getStarCount());
        }
        if (typed == 3) {
            nodeService.update(Wrappers.lambdaUpdate(Node.class).eq(Node::getId, targetId).setSql("starCount = starCount + 1"));
            return ResultUtils.success(nodeService.getOne(Wrappers.lambdaQuery(Node.class).select(Node::getStarCount).eq(Node::getId, targetId)).getStarCount());
        }
        if (typed == 5) {
            resourceService.update(Wrappers.lambdaUpdate(Resource.class).eq(Resource::getId, targetId).setSql("starCount = starCount + 1"));
            return ResultUtils.success(resourceService.getOne(Wrappers.lambdaQuery(Resource.class).select(Resource::getStarCount).eq(Resource::getId, targetId)).getStarCount());
        }

        throw new BusinessException(ErrorCode.PARAMS_ERROR);
    }

    @GetMapping("/unStar")
    BaseResponse unStar(@RequestParam Long targetId, @RequestParam int typed, HttpServletRequest httpServletRequest) {
        // 校验参数合理性
        if (typed == 0 || typed == 1) {
            if (!infoService.checkExist(targetId, typed)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 3) {
            if (!nodeService.checkExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 5) {
            if (!resourceService.checkExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        // 重复收藏校验
        var isExist = starService.count(Wrappers.lambdaQuery(Star.class).eq(Star::getTargetId, targetId).eq(Star::getUserId, userService.getLoginUser(httpServletRequest).getId()));
        if (isExist == 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR);
        }
        var opUserId = userService.getLoginUser(httpServletRequest).getId();
        starService.remove(Wrappers.lambdaQuery(Star.class).eq(Star::getTargetId, targetId).eq(Star::getUserId, opUserId));
        // update count
        if (typed == 0 || typed == 1) {
            infoService.update(Wrappers.lambdaUpdate(Info.class).eq(Info::getId, targetId).setSql("starCount = starCount - 1"));
        }
        if (typed == 3) {
            nodeService.update(Wrappers.lambdaUpdate(Node.class).eq(Node::getId, targetId).setSql("starCount = starCount - 1"));
        }
        if (typed == 5) {
            resourceService.update(Wrappers.lambdaUpdate(Resource.class).eq(Resource::getId, targetId).setSql("starCount = starCount - 1"));
        }
        // return count
        if (typed == 0 || typed == 1) {
            return ResultUtils.success(infoService.getOne(Wrappers.lambdaQuery(Info.class).select(Info::getStarCount).eq(Info::getId, targetId)).getStarCount());
        }
        if (typed == 3) {
            return ResultUtils.success(nodeService.getOne(Wrappers.lambdaQuery(Node.class).select(Node::getStarCount).eq(Node::getId, targetId)).getStarCount());
        }
        if (typed == 5) {
            return ResultUtils.success(resourceService.getOne(Wrappers.lambdaQuery(Resource.class).select(Resource::getStarCount).eq(Resource::getId, targetId)).getStarCount());
        }
        throw new BusinessException(ErrorCode.PARAMS_ERROR);
    }

    @GetMapping("/follow")
    BaseResponse follow(@RequestParam Long targetId, @RequestParam int typed, HttpServletRequest httpServletRequest) {
        var opUserId = userService.getLoginUser(httpServletRequest).getId();
        // targetId 真实性校验 TODO
        // 重复关注校验
        var count = 0L;
        if (typed == 2) {
            count = userEventService.count(Wrappers.lambdaQuery(UserEvent.class).eq(UserEvent::getEventId, targetId).eq(UserEvent::getUserId, opUserId));
        }
        if (typed == 4) {
            count = userProjectService.count(Wrappers.lambdaQuery(UserProject.class).eq(UserProject::getProjecteId, targetId).eq(UserProject::getUserId, opUserId));
        }
        if (typed == 7) {
            count = userFollowService.count(Wrappers.lambdaQuery(UserFollow.class).eq(UserFollow::getFriendUid, targetId).eq(UserFollow::getFollowUid, opUserId));
        }
        if (count >= 1L) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR);
        }

        // 执行关注
        if (typed == 2) {
            UserEvent userEvent = new UserEvent();
            userEvent.setUserId(opUserId);
            userEvent.setEventId(targetId);
            userEventService.save(userEvent);
        }
        if (typed == 4) {
            UserProject userProject = new UserProject();
            userProject.setUserId(opUserId);
            userProject.setProjecteId(targetId);
            userProjectService.save(userProject);

        }
        if (typed == 7) {
            NotifyFollow notifyFollow = new NotifyFollow();
            notifyFollow.setUserId(targetId);
            notifyFollow.setFromId(opUserId);
            notifyFollowService.save(notifyFollow);

            UserFollow userFollow = new UserFollow();
            userFollow.setFollowUid(opUserId);
            userFollow.setFriendUid(targetId);
            userFollowService.save(userFollow);

            var userChannel = UserChannelRelation.get(notifyFollow.getUserId());
            if (userChannel != null) {
                webSocketServer.sendMessage(MsgActionEnum.BUSINESS.type, "SERVER", NotifyHandler.createNotifyMsgBody("3"), userChannel);
            }
        }

        return ResultUtils.success(null);
    }

    @GetMapping("/unFollow")
    BaseResponse unFollow(@RequestParam Long targetId, @RequestParam int typed, HttpServletRequest
            httpServletRequest) {
        var opUserId = userService.getLoginUser(httpServletRequest).getId();
        if (typed == 2) {
            UserEvent userEvent = new UserEvent();
            userEvent.setUserId(opUserId);
            userEvent.setEventId(targetId);
            userEventService.remove(Wrappers.lambdaQuery(UserEvent.class).eq(UserEvent::getUserId, userEvent.getUserId()).eq(UserEvent::getEventId, userEvent.getEventId()));
        }
        if (typed == 4) {
            UserProject userProject = new UserProject();
            userProject.setUserId(opUserId);
            userProject.setProjecteId(targetId);
            userProjectService.remove(Wrappers.lambdaQuery(UserProject.class).eq(UserProject::getUserId, userProject.getUserId()).eq(UserProject::getProjecteId, userProject.getProjecteId()));
        }
        if (typed == 7) {
            UserFollow userFollow = new UserFollow();
            userFollow.setFollowUid(opUserId);
            userFollow.setFriendUid(targetId);
            userFollowService.remove(Wrappers.lambdaQuery(UserFollow.class).eq(UserFollow::getFollowUid, userFollow.getFollowUid()).eq(UserFollow::getFriendUid, userFollow.getFriendUid()));
            notifyFollowService.remove(Wrappers.lambdaQuery(NotifyFollow.class).eq(NotifyFollow::getUserId, targetId).eq(NotifyFollow::getFromId, opUserId));
        }
        return ResultUtils.success(null);
    }

    @GetMapping("/report")
    BaseResponse report() {
        return ResultUtils.success(null);
    }

    @GetMapping("/delete")
    BaseResponse delete() {
        return ResultUtils.success(null);
    }

    @GetMapping("/linkToNode")
    @AuthCheck(mustPermission = "eventer")
    BaseResponse linkToNode(@RequestParam Long targetId, @RequestParam int typed,
                            @RequestParam Long nodeId, HttpServletRequest request) throws JsonProcessingException {
        var node = nodeService.getById(nodeId);
        NodeTargetIds nodeTargetIds = null;
        if (node.getTargetIds() == null) {
            nodeTargetIds = new NodeTargetIds();
            nodeTargetIds.setInfos(new ArrayList<NodeTargetIds.NodeTargetItem>());
            nodeTargetIds.setExps(new ArrayList<NodeTargetIds.NodeTargetItem>());
            nodeTargetIds.setResources(new ArrayList<NodeTargetIds.NodeTargetItem>());
        } else {
            nodeTargetIds = node.getTargetIds();
        }
        if (typed == 0) {
            NodeTargetIds.NodeTargetItem nodeTargetItem = new NodeTargetIds.NodeTargetItem();
            nodeTargetItem.setTargetId(targetId);
            var data = infoService.getOne(Wrappers.lambdaQuery(Info.class).select(Info::getContent, Info::getUserId).eq(Info::getId, targetId));
            nodeTargetItem.setContent(data.getContent().length() <= 40 ? data.getContent() : data.getContent().substring(0, 40));
            NodeTargetIds.TargetUser targetUser = new NodeTargetIds.TargetUser();
            targetUser.setUserName(userService.getOne(Wrappers.lambdaQuery(User.class).select(User::getUserName).eq(User::getId, data.getUserId())).getUserName());
            nodeTargetItem.setUser(targetUser);
            nodeTargetIds.getInfos().add(nodeTargetItem);
            nodeService.update(Wrappers.lambdaUpdate(Node.class).eq(Node::getId, nodeId).set(Node::getTargetIds, OMUtil.INSTANCE.getObjectMapper().writeValueAsString(nodeTargetIds)));
        }
        if (typed == 5) {
            NodeTargetIds.NodeTargetItem nodeTargetItem = new NodeTargetIds.NodeTargetItem();
            nodeTargetItem.setTargetId(targetId);
            var data = resourceService.getOne(Wrappers.lambdaQuery(Resource.class).select(Resource::getContent, Resource::getUserId).eq(Resource::getId, targetId));
            nodeTargetItem.setContent(data.getContent().length() <= 40 ? data.getContent() : data.getContent().substring(0, 40));
            NodeTargetIds.TargetUser targetUser = new NodeTargetIds.TargetUser();
            targetUser.setUserName(userService.getOne(Wrappers.lambdaQuery(User.class).select(User::getUserName).eq(User::getId, data.getUserId())).getUserName());
            nodeTargetItem.setUser(targetUser);
            nodeTargetIds.getResources().add(nodeTargetItem);
            nodeService.update(Wrappers.lambdaUpdate(Node.class).eq(Node::getId, nodeId).set(Node::getTargetIds, OMUtil.INSTANCE.getObjectMapper().writeValueAsString(nodeTargetIds)));
        }
        if (typed == 1) {
            NodeTargetIds.NodeTargetItem nodeTargetItem = new NodeTargetIds.NodeTargetItem();
            nodeTargetItem.setTargetId(targetId);
            var data = infoService.getOne(Wrappers.lambdaQuery(Info.class).select(Info::getContent, Info::getUserId).eq(Info::getId, targetId));
            nodeTargetItem.setContent(data.getContent().length() <= 40 ? data.getContent() : data.getContent().substring(0, 40));
            NodeTargetIds.TargetUser targetUser = new NodeTargetIds.TargetUser();
            targetUser.setUserName(userService.getOne(Wrappers.lambdaQuery(User.class).select(User::getUserName).eq(User::getId, data.getUserId())).getUserName());
            nodeTargetItem.setUser(targetUser);
            nodeTargetIds.getExps().add(nodeTargetItem);
            nodeService.update(Wrappers.lambdaUpdate(Node.class).eq(Node::getId, nodeId).set(Node::getTargetIds, OMUtil.INSTANCE.getObjectMapper().writeValueAsString(nodeTargetIds)));
        }
        return ResultUtils.success(null);
    }

    @GetMapping("/unLinkFromNode")
    @AuthCheck(mustPermission = "eventer")
    BaseResponse unLinkFromNode(@RequestParam Long targetId, @RequestParam int typed,
                                @RequestParam Long nodeId, HttpServletRequest request) throws JsonProcessingException {
        var nodeTargetIds = nodeService.getOne(Wrappers.lambdaQuery(Node.class).select(Node::getTargetIds).eq(Node::getId, nodeId)).getTargetIds();
        if (typed == 0) {
            nodeTargetIds.getInfos().removeIf(e -> e.getTargetId().equals(targetId));
        }
        if (typed == 5) {
            nodeTargetIds.getResources().removeIf(e -> e.getTargetId().equals(targetId));
        }
        if (typed == 1) {
            nodeTargetIds.getExps().removeIf(e -> e.getTargetId().equals(targetId));
        }
        nodeService.update(Wrappers.lambdaUpdate(Node.class).eq(Node::getId, nodeId).set(Node::getTargetIds, OMUtil.INSTANCE.getObjectMapper().writeValueAsString(nodeTargetIds)));
        return ResultUtils.success(null);
    }

    @GetMapping("/linkToDatabase")
    @AuthCheck(mustPermission = "projecter")
    BaseResponse linkToDatabase(@RequestParam Long fileId, @RequestParam int subId, @RequestParam Long projectId, HttpServletRequest request) {
        fileService.update(Wrappers.lambdaUpdate(File.class).eq(File::getId, fileId).set(File::getSubId, subId));

        userProjectService.list(Wrappers.lambdaQuery(UserProject.class).eq(UserProject::getProjecteId, projectId)).forEach(e -> {
            NotifyResource notifyResource = new NotifyResource();
            notifyResource.setUserId(e.getUserId());
            notifyResource.setProjectId(projectId);
            notifyResource.setResourceId(fileId);
            notifyResource.setIsRead(0);
            notifyResourceService.save(notifyResource);
        });
        return ResultUtils.success(null);
    }

    @GetMapping("/unLinkFromDatabase")
    @AuthCheck(mustPermission = "projecter")
    BaseResponse unLinkFromDatabase(@RequestParam Long fileId, HttpServletRequest request) {
        fileService.update(Wrappers.lambdaUpdate(File.class).eq(File::getId, fileId).set(File::getSubId, 0));
        return ResultUtils.success(null);
    }
}
