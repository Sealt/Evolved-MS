package com.benin.evolved.action.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.benin.evolved.action.client.PostClient;
import com.benin.evolved.action.client.UserClient;
import com.benin.evolved.action.model.dto.notify.NotifyPush;
import com.benin.evolved.action.model.entity.*;
import com.benin.evolved.action.model.vo.flow.InfoVO;
import com.benin.evolved.action.model.vo.flow.NodeVO;
import com.benin.evolved.action.model.vo.flow.ResVO;
import com.benin.evolved.action.service.*;
import com.benin.evolved.common.annotation.AuthCheck;
import com.benin.evolved.common.model.BaseResponse;
import com.benin.evolved.common.model.ErrorCode;
import com.benin.evolved.common.model.PageResponse;
import com.benin.evolved.common.utils.ResultUtils;
import com.benin.evolved.common.exception.BusinessException;
import com.benin.evolved.action.model.dto.action.CommentDTO;
import com.benin.evolved.action.model.dto.flow.FlowUser;
import com.benin.evolved.action.model.vo.action.CommentVO;
import com.benin.evolved.common.utils.NetUtils;
import com.benin.evolved.common.utils.UserContext;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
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
    @Resource
    ICommentService commentService;
    @Resource
    ILikedService likedService;
    @Resource
    UserClient userClient;
    @Resource
    private IStarService starService;
    @Resource
    private PostClient postClient;
    @Resource
    private RabbitTemplate rabbitTemplate;
    
    @GetMapping("/like")
    BaseResponse like(@RequestParam Long targetId, @RequestParam int typed, HttpServletRequest httpServletRequest) {
        var isExist = likedService.count(Wrappers.lambdaQuery(Liked.class).eq(Liked::getTargetId, targetId).eq(Liked::getUserId, UserContext.getUserId()));
        if (isExist != 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR);
        }
        // 校验参数合理性
        if (typed == 0 || typed == 1) {
            if (!postClient.checkInfoExist(targetId, typed)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 3) {
            if (!postClient.checkNodeExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 5) {
            if (!postClient.checkResourceExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 6) {
            if (!commentService.checkExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        var opUserId = UserContext.getUserId();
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
            Info info = postClient.getOneInfo(targetId);
            notifyLike.setUserId(info.getUserId());
            if (!Objects.equals(notifyLike.getUserId(), notifyLike.getFromId())) {
                rabbitTemplate.convertAndSend("message.direct", "notify.like", notifyLike);
            }
            postClient.addInfoAction(targetId,"like");
            rabbitTemplate.convertAndSend("message.direct", "message.push", new NotifyPush(){{
                setUserId(info.getUserId());
                setType("like");
            }});
            return ResultUtils.success(info.getLikeCount() + 1);
        } else if (typed == 3) {
            Node node = postClient.getOneNode(targetId);
            notifyLike.setUserId(node.getUserId());
            if (!Objects.equals(notifyLike.getUserId(), notifyLike.getFromId())) {
                rabbitTemplate.convertAndSend("message.direct", "notify.like", notifyLike);
            }
            postClient.addNodeAction(targetId,"like");
            rabbitTemplate.convertAndSend("message.direct", "message.push", new NotifyPush(){{
                setUserId(node.getUserId());
                setType("like");
            }});
            return ResultUtils.success(node.getLikeCount()+1);
        } else if (typed == 5) {
            EvolveResource resource = postClient.getOneResource(targetId);
            notifyLike.setUserId(resource.getUserId());
            if (!Objects.equals(notifyLike.getUserId(), notifyLike.getFromId())) {
                rabbitTemplate.convertAndSend("message.direct", "notify.like", notifyLike);
            }
            postClient.addResourceAction(targetId,"like");
            rabbitTemplate.convertAndSend("message.direct", "message.push", new NotifyPush(){{
                setUserId(resource.getUserId());
                setType("like");
            }});
            return ResultUtils.success(resource.getLikeCount()+1);
        } else if (typed == 6) {
            Comment comment = commentService.getOne(Wrappers.lambdaQuery(Comment.class).select(Comment::getId, Comment::getUserId, Comment::getLikeCount).eq(Comment::getId, targetId));
            int likeCount = comment.getLikeCount();
            notifyLike.setUserId(comment.getUserId());
            if (!Objects.equals(notifyLike.getUserId(), notifyLike.getFromId())) {
                rabbitTemplate.convertAndSend("message.direct", "notify.like", notifyLike);
            }
            commentService.update(Wrappers.lambdaUpdate(Comment.class).eq(Comment::getId, targetId).set(Comment::getLikeCount, likeCount + 1));
            rabbitTemplate.convertAndSend("message.direct", "message.push", new NotifyPush(){{
                setUserId(comment.getUserId());
                setType("like");
            }});
            return ResultUtils.success(comment.getLikeCount()+1);
        } else {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
    }

    @GetMapping("/unLike")
    BaseResponse unLike(@RequestParam Long targetId, @RequestParam int typed, HttpServletRequest httpServletRequest) {
        // 校验参数合理性
        if (typed == 0 || typed == 1) {
            if (!postClient.checkInfoExist(targetId, typed)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 3) {
            if (!postClient.checkNodeExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 5) {
            if (!postClient.checkResourceExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 6) {
            if (!commentService.checkExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        var opUserId = UserContext.getUserId();
        var isRemoved = likedService.remove(Wrappers.lambdaQuery(Liked.class).eq(Liked::getTargetId, targetId).eq(Liked::getUserId, opUserId));
        if (!isRemoved) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR);
        }

        if (typed == 0 || typed == 1) { // TODO
            int likeCount = postClient.getOneInfo(targetId).getLikeCount();
//            notifyLikeService.remove(Wrappers.lambdaQuery(NotifyLike.class).eq(NotifyLike::getTargetId, targetId).eq(NotifyLike::getFromId, opUserId));
            postClient.minusInfoAction(targetId,"like");
            return ResultUtils.success(likeCount - 1);
        }
        if (typed == 3) {
            int likeCount = postClient.getOneNode(targetId).getLikeCount();
//            notifyLikeService.remove(Wrappers.lambdaQuery(NotifyLike.class).eq(NotifyLike::getTargetId, targetId).eq(NotifyLike::getFromId, opUserId));
            postClient.minusNodeAction(targetId,"like");
            return ResultUtils.success(likeCount - 1);
        }
        if (typed == 5) {
            int likeCount = postClient.getOneResource(targetId).getLikeCount();
//            notifyLikeService.remove(Wrappers.lambdaQuery(NotifyLike.class).eq(NotifyLike::getTargetId, targetId).eq(NotifyLike::getFromId, opUserId));
            postClient.minusResourceAction(targetId,"like");
            return ResultUtils.success(likeCount - 1);
        }
        if (typed == 6) {
            int likeCount = commentService.getOne(Wrappers.lambdaQuery(Comment.class).select(Comment::getLikeCount).eq(Comment::getId, targetId)).getLikeCount();
//            notifyLikeService.remove(Wrappers.lambdaQuery(NotifyLike.class).eq(NotifyLike::getTargetId, targetId).eq(NotifyLike::getFromId, opUserId));
            commentService.update(Wrappers.lambdaUpdate(Comment.class).eq(Comment::getId, targetId).set(Comment::getLikeCount, likeCount - 1));
            return ResultUtils.success(likeCount - 1);
        }
        throw new BusinessException(ErrorCode.PARAMS_ERROR);
    }

    @GetMapping("/gain")
    BaseResponse gain(@RequestParam Long fileId) { // TODO
//        fileService.update(Wrappers.lambdaUpdate(File.class).eq(File::getId, fileId).setSql("gainCount = gainCount + 1"));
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
            var targetInfo = postClient.getOneInfo(commentDTO.getTargetId());
            notifyComment.setUserId(targetInfo.getUserId());
            postClient.addInfoAction(commentDTO.getTargetId(),"comment");
        }
        if (commentDTO.getTargetType() == 3) {
            notifyComment.setTyped(commentDTO.getTargetType());
            var targetNode = postClient.getOneNode(commentDTO.getTargetId());
            notifyComment.setUserId(targetNode.getUserId());
            postClient.addNodeAction(commentDTO.getTargetId(),"comment");
        }
        if (commentDTO.getTargetType() == 5) {
            notifyComment.setTyped(commentDTO.getTargetType());
            var targetRes = postClient.getOneResource(commentDTO.getTargetId());
            notifyComment.setUserId(targetRes.getUserId());
            postClient.addResourceAction(commentDTO.getTargetId(),"comment");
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
        // notify TODO
        notifyComment.setFromId(UserContext.getUserId());
        if (!Objects.equals(notifyComment.getUserId(), notifyComment.getFromId())) {
            rabbitTemplate.convertAndSend("message.direct", "notify.comment", notifyComment);
        }
        rabbitTemplate.convertAndSend("message.direct", "message.push", new NotifyPush(){{
            setUserId(notifyComment.getUserId());
            setType("comment");
        }});
        // return commentVO
        if (comment.getReplyCommentId() == null){
            CommentVO commentVO = commentService.getOne(Wrappers.lambdaQuery(Comment.class).eq(Comment::getId,comment.getId())).convertVO();
            commentVO.setUser(userClient.getFlowUser(commentVO.getUserId()));
            return ResultUtils.success(commentVO);
        } else {
            Comment fatherComment = commentService.getOne(Wrappers.lambdaQuery(Comment.class).eq(Comment::getId, comment.getReplyCommentId()));
            CommentVO commentVO = fatherComment.convertVO();
            commentVO.setUser(userClient.getFlowUser(commentVO.getUserId()));
            commentVO.setReplyUser(userClient.getFlowUser(commentVO.getReplyUserId()));
            commentVO.setIsLike(likedService.count(Wrappers.lambdaQuery(Liked.class).eq(Liked::getTargetId, commentVO.getId()).eq(Liked::getUserId, UserContext.getUserId())) != 0 ? true : null);
            var commentSon = commentService.list(Wrappers.lambdaQuery(Comment.class).eq(Comment::getReplyCommentId, commentVO.getId()));
            var commentSonVO = new ArrayList<CommentVO>();
            for (Comment com : commentSon) {
                var comVO = com.convertVO();
                var userInfo = userClient.getFlowUser(comVO.getUserId());
                comVO.setUser(userInfo);
                if (comVO.getReplyUserId() != null) {
                    var replyInfo = userClient.getFlowUser(comVO.getReplyUserId());
                    comVO.setReplyUser(replyInfo);
                }
                comVO.setIsLike(likedService.count(Wrappers.lambdaQuery(Liked.class).eq(Liked::getTargetId, comVO.getId()).eq(Liked::getUserId, UserContext.getUserId())) != 0 ? true : null);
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
        var userInfos = userClient.listFlowUser(userIds);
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
                var userInfo = userClient.getFlowUser(commentVO.getUserId());
                commentVO.setUser(userInfo);
                if (commentVO.getReplyUserId() != null) {
                    var replyInfo = userClient.getFlowUser(commentVO.getReplyUserId());
                    commentVO.setReplyUser(replyInfo);
                }
                commentVO.setIsLike(likedService.count(Wrappers.lambdaQuery(Liked.class).eq(Liked::getTargetId, commentVO.getId()).eq(Liked::getUserId, UserContext.getUserId())) != 0 ? true : null);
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
        List<Liked> likeInfos = likedService.list(Wrappers.lambdaQuery(Liked.class).eq(Liked::getUserId, UserContext.getUserId()).in(Liked::getTargetId, commentIds));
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
            if (!postClient.checkInfoExist(targetId, typed)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 3) {
            if (!postClient.checkNodeExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 5) {
            if (!postClient.checkResourceExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        // 重复收藏校验
        var isExist = starService.count(Wrappers.lambdaQuery(Star.class).eq(Star::getTargetId, targetId).eq(Star::getUserId, UserContext.getUserId()));
        if (isExist != 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR);
        }
        var opUserId = UserContext.getUserId();
        Star star = new Star();
        star.setUserId(opUserId);
        star.setTargetId(targetId);
        star.setTyped(typed);
        starService.save(star);
        // update count and return count
        if (typed == 0 || typed == 1) {
            postClient.addInfoAction(targetId,"star");
            return ResultUtils.success(postClient.getOneInfo(targetId).getStarCount());
        }
        if (typed == 3) {
            postClient.addNodeAction(targetId,"star");
            return ResultUtils.success(postClient.getOneNode(targetId).getStarCount());
        }
        if (typed == 5) {
            postClient.addResourceAction(targetId,"star");
            return ResultUtils.success(postClient.getOneResource(targetId).getStarCount());
        }

        throw new BusinessException(ErrorCode.PARAMS_ERROR);
    }

    @GetMapping("/unStar")
    BaseResponse unStar(@RequestParam Long targetId, @RequestParam int typed, HttpServletRequest httpServletRequest) {
        // 校验参数合理性
        if (typed == 0 || typed == 1) {
            if (!postClient.checkInfoExist(targetId, typed)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 3) {
            if (!postClient.checkNodeExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else if (typed == 5) {
            if (!postClient.checkResourceExist(targetId)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        } else {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        // 重复收藏校验
        var isExist = starService.count(Wrappers.lambdaQuery(Star.class).eq(Star::getTargetId, targetId).eq(Star::getUserId, UserContext.getUserId()));
        if (isExist == 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR);
        }
        var opUserId = UserContext.getUserId();
        starService.remove(Wrappers.lambdaQuery(Star.class).eq(Star::getTargetId, targetId).eq(Star::getUserId, opUserId));
        // update count
        if (typed == 0 || typed == 1) {
            postClient.minusInfoAction(targetId,"star");
            return ResultUtils.success(postClient.getOneInfo(targetId).getStarCount());
        }
        if (typed == 3) {
            postClient.minusNodeAction(targetId,"star");
            return ResultUtils.success(postClient.getOneNode(targetId).getStarCount());
        }
        if (typed == 5) {
            postClient.minusResourceAction(targetId,"star");
            return ResultUtils.success(postClient.getOneResource(targetId).getStarCount());
        }
        throw new BusinessException(ErrorCode.PARAMS_ERROR);
    }

    @GetMapping("/follow")
    BaseResponse follow(@RequestParam Long targetId, @RequestParam int typed, HttpServletRequest httpServletRequest) {
        var opUserId = UserContext.getUserId();
        // targetId 真实性校验 TODO
        // 重复关注校验
        var count = 0L;
        if (typed == 2) {
            count = userClient.countUserEvent(targetId,opUserId);
        }
        if (typed == 4) {
            count = userClient.countUserProject(targetId,opUserId);
        }
        if (typed == 7) {
            count = userClient.countUserFollow(targetId,opUserId);
        }
        if (count >= 1L) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR);
        }

        // 执行关注
        if (typed == 2) {
            UserEvent userEvent = new UserEvent();
            userEvent.setUserId(opUserId);
            userEvent.setEventId(targetId);
            userClient.saveUserEvent(userEvent);
        }
        if (typed == 4) {
            UserProject userProject = new UserProject();
            userProject.setUserId(opUserId);
            userProject.setProjecteId(targetId);
            userClient.saveUserProject(userProject);

        }
        if (typed == 7) {
            NotifyFollow notifyFollow = new NotifyFollow();
            notifyFollow.setUserId(targetId);
            notifyFollow.setFromId(opUserId);
            rabbitTemplate.convertAndSend("message.direct", "notify.follow", notifyFollow);

            UserFollow userFollow = new UserFollow();
            userFollow.setFollowUid(opUserId);
            userFollow.setFriendUid(targetId);
            userClient.saveUserFollow(userFollow);

            rabbitTemplate.convertAndSend("message.direct", "message.push", new NotifyPush(){{
                setUserId(targetId);
                setType("follow");
            }});
        }

        return ResultUtils.success(null);
    }

    @GetMapping("/unFollow")
    BaseResponse unFollow(@RequestParam Long targetId, @RequestParam int typed, HttpServletRequest
            httpServletRequest) {
        var opUserId = UserContext.getUserId();
        if (typed == 2) {
            UserEvent userEvent = new UserEvent();
            userEvent.setUserId(opUserId);
            userEvent.setEventId(targetId);
            userClient.removeUserEvent(userEvent);
        }
        if (typed == 4) {
            UserProject userProject = new UserProject();
            userProject.setUserId(opUserId);
            userProject.setProjecteId(targetId);
            userClient.removeUserProject(userProject);
        }
        if (typed == 7) {
            UserFollow userFollow = new UserFollow();
            userFollow.setFollowUid(opUserId);
            userFollow.setFriendUid(targetId);
            userClient.removeUserFollow(userFollow);
//            notifyFollowService.remove(Wrappers.lambdaQuery(NotifyFollow.class).eq(NotifyFollow::getUserId, targetId).eq(NotifyFollow::getFromId, opUserId));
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
//        var node = nodeService.getById(nodeId); TODO
//        NodeTargetIds nodeTargetIds = null;
//        if (node.getTargetIds() == null) {
//            nodeTargetIds = new NodeTargetIds();
//            nodeTargetIds.setInfos(new ArrayList<NodeTargetIds.NodeTargetItem>());
//            nodeTargetIds.setExps(new ArrayList<NodeTargetIds.NodeTargetItem>());
//            nodeTargetIds.setResources(new ArrayList<NodeTargetIds.NodeTargetItem>());
//        } else {
//            nodeTargetIds = node.getTargetIds();
//        }
//        if (typed == 0) {
//            NodeTargetIds.NodeTargetItem nodeTargetItem = new NodeTargetIds.NodeTargetItem();
//            nodeTargetItem.setTargetId(targetId);
//            var data = infoService.getOne(Wrappers.lambdaQuery(Info.class).select(Info::getContent, Info::getUserId).eq(Info::getId, targetId));
//            nodeTargetItem.setContent(data.getContent().length() <= 40 ? data.getContent() : data.getContent().substring(0, 40));
//            NodeTargetIds.TargetUser targetUser = new NodeTargetIds.TargetUser();
//            targetUser.setUserName(userService.getOne(Wrappers.lambdaQuery(User.class).select(User::getUserName).eq(User::getId, data.getUserId())).getUserName());
//            nodeTargetItem.setUser(targetUser);
//            nodeTargetIds.getInfos().add(nodeTargetItem);
//            nodeService.update(Wrappers.lambdaUpdate(Node.class).eq(Node::getId, nodeId).set(Node::getTargetIds, OMUtil.INSTANCE.getObjectMapper().writeValueAsString(nodeTargetIds)));
//        }
//        if (typed == 5) {
//            NodeTargetIds.NodeTargetItem nodeTargetItem = new NodeTargetIds.NodeTargetItem();
//            nodeTargetItem.setTargetId(targetId);
//            var data = resourceService.getOne(Wrappers.lambdaQuery(Resource.class).select(Resource::getContent, Resource::getUserId).eq(Resource::getId, targetId));
//            nodeTargetItem.setContent(data.getContent().length() <= 40 ? data.getContent() : data.getContent().substring(0, 40));
//            NodeTargetIds.TargetUser targetUser = new NodeTargetIds.TargetUser();
//            targetUser.setUserName(userService.getOne(Wrappers.lambdaQuery(User.class).select(User::getUserName).eq(User::getId, data.getUserId())).getUserName());
//            nodeTargetItem.setUser(targetUser);
//            nodeTargetIds.getResources().add(nodeTargetItem);
//            nodeService.update(Wrappers.lambdaUpdate(Node.class).eq(Node::getId, nodeId).set(Node::getTargetIds, OMUtil.INSTANCE.getObjectMapper().writeValueAsString(nodeTargetIds)));
//        }
//        if (typed == 1) {
//            NodeTargetIds.NodeTargetItem nodeTargetItem = new NodeTargetIds.NodeTargetItem();
//            nodeTargetItem.setTargetId(targetId);
//            var data = infoService.getOne(Wrappers.lambdaQuery(Info.class).select(Info::getContent, Info::getUserId).eq(Info::getId, targetId));
//            nodeTargetItem.setContent(data.getContent().length() <= 40 ? data.getContent() : data.getContent().substring(0, 40));
//            NodeTargetIds.TargetUser targetUser = new NodeTargetIds.TargetUser();
//            targetUser.setUserName(userService.getOne(Wrappers.lambdaQuery(User.class).select(User::getUserName).eq(User::getId, data.getUserId())).getUserName());
//            nodeTargetItem.setUser(targetUser);
//            nodeTargetIds.getExps().add(nodeTargetItem);
//            nodeService.update(Wrappers.lambdaUpdate(Node.class).eq(Node::getId, nodeId).set(Node::getTargetIds, OMUtil.INSTANCE.getObjectMapper().writeValueAsString(nodeTargetIds)));
//        }
        return ResultUtils.success(null);
    }

    @GetMapping("/unLinkFromNode")
    @AuthCheck(mustPermission = "eventer")
    BaseResponse unLinkFromNode(@RequestParam Long targetId, @RequestParam int typed,
                                @RequestParam Long nodeId, HttpServletRequest request) throws JsonProcessingException {
//        var nodeTargetIds = nodeService.getOne(Wrappers.lambdaQuery(Node.class).select(Node::getTargetIds).eq(Node::getId, nodeId)).getTargetIds();
//        if (typed == 0) {
//            nodeTargetIds.getInfos().removeIf(e -> e.getTargetId().equals(targetId));
//        }
//        if (typed == 5) {
//            nodeTargetIds.getResources().removeIf(e -> e.getTargetId().equals(targetId));
//        }
//        if (typed == 1) {
//            nodeTargetIds.getExps().removeIf(e -> e.getTargetId().equals(targetId));
//        } TODO
//        nodeService.update(Wrappers.lambdaUpdate(Node.class).eq(Node::getId, nodeId).set(Node::getTargetIds, OMUtil.INSTANCE.getObjectMapper().writeValueAsString(nodeTargetIds)));
        return ResultUtils.success(null);
    }

    @GetMapping("/linkToDatabase")
    @AuthCheck(mustPermission = "projecter")
    BaseResponse linkToDatabase(@RequestParam Long fileId, @RequestParam int subId, @RequestParam Long projectId, HttpServletRequest request) {
//        fileService.update(Wrappers.lambdaUpdate(File.class).eq(File::getId, fileId).set(File::getSubId, subId));
//
//        userProjectService.list(Wrappers.lambdaQuery(UserProject.class).eq(UserProject::getProjecteId, projectId)).forEach(e -> {
//            NotifyResource notifyResource = new NotifyResource();
//            notifyResource.setUserId(e.getUserId());
//            notifyResource.setProjectId(projectId);
//            notifyResource.setResourceId(fileId);
//            notifyResource.setIsRead(0);
//            notifyResourceService.save(notifyResource);
//        }); TODO
        return ResultUtils.success(null);
    }

    @GetMapping("/unLinkFromDatabase")
    @AuthCheck(mustPermission = "projecter")
    BaseResponse unLinkFromDatabase(@RequestParam Long fileId, HttpServletRequest request) {
//        fileService.update(Wrappers.lambdaUpdate(File.class).eq(File::getId, fileId).set(File::getSubId, 0)); TODO
        return ResultUtils.success(null);
    }

    @GetMapping("/getStars")
    public BaseResponse getStars(@RequestParam("size") int size, @RequestParam("current") int current, @RequestParam int typed, HttpServletRequest request) {
        var starLists = starService.page(new Page<>(current, size), Wrappers.lambdaQuery(Star.class).eq(Star::getUserId, UserContext.getUserId()).eq(Star::getTyped, typed).orderByDesc(Star::getCreateTime));
        Set<Long> targetIds = starLists.getRecords().stream().map(Star::getTargetId).collect(Collectors.toSet());
        if (targetIds.isEmpty()) {
            return ResultUtils.success(new ArrayList<>());
        }
        PageResponse pageResponse = new PageResponse();
        pageResponse.setPageSize(starLists.getPages());
        pageResponse.setCurrent(starLists.getCurrent());
        pageResponse.setTotal(starLists.getTotal());
        if (typed == 0 || typed == 1) {
            IPage<InfoVO> results = postClient.getInfoFlow(targetIds, UserContext.getUserId());
            pageResponse.setData(results.getRecords());
            return ResultUtils.success(pageResponse);
        } else if (typed == 5) {
            IPage<ResVO> results = postClient.getResFlow(targetIds, UserContext.getUserId());
            pageResponse.setData(results.getRecords());
            return ResultUtils.success(pageResponse);
        } else if (typed == 3) {
            IPage<NodeVO> results =postClient.getNodeFlow(targetIds, UserContext.getUserId());
            pageResponse.setData(results.getRecords());
            return ResultUtils.success(pageResponse);
        } else {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
    }

    // FEIGN

    @GetMapping("/getLikeCountByUser")
    public Integer getLikeCountByUser(@RequestParam("userId") Long userId) {
        var commentIds = commentService.list(Wrappers.lambdaQuery(Comment.class).eq(Comment::getUserId, userId)).stream().map(Comment::getId).toList();
        var targetIds = postClient.getPostIdsByUser(userId);
        targetIds.addAll(commentIds);
        if (targetIds.isEmpty()) {
            return 0;
        } else {
            var likedCount = (int) likedService.count(Wrappers.lambdaQuery(Liked.class).in(Liked::getTargetId, targetIds));
            return likedCount;
        }
    }

    @PostMapping("/listComment")
    public List<Comment> listComment(@RequestBody HashSet<Long> commentIds) {
        return commentService.list(Wrappers.lambdaQuery(Comment.class).in(Comment::getId, commentIds));
    }
}
