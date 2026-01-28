package com.benin.evolved.message.consumer;

import com.benin.evolved.message.model.dto.notify.NotifyPush;
import com.benin.evolved.message.model.entity.*;
import com.benin.evolved.message.netty.MsgActionEnum;
import com.benin.evolved.message.netty.NotifyHandler;
import com.benin.evolved.message.netty.UserChannelRelation;
import com.benin.evolved.message.service.*;
import com.benin.evolved.message.websocket.WebSocketServer;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * @Author Benin
 * @Description
 * @Since 2024/12/13 18:36
 */
@Component
public class NotifyConsumer {

    private final INotifyCommentService notifyCommentService;
    private final INotifyEventService notifyEventService;
    private final INotifyFollowService notifyFollowService;
    private final INotifyGainService notifyGainService;
    private final INotifyLikeService notifyLikeService;
    private final INotifyResourceService notifyResourceService;
    private final WebSocketServer webSocketServer;

    NotifyConsumer(WebSocketServer webSocketServer, INotifyCommentService notifyCommentService, INotifyEventService notifyEventService, INotifyFollowService notifyFollowService, INotifyGainService notifyGainService, INotifyLikeService notifyLikeService, INotifyResourceService notifyResourceService){
        this.webSocketServer = webSocketServer;
        this.notifyCommentService = notifyCommentService;
        this.notifyEventService = notifyEventService;
        this.notifyFollowService = notifyFollowService;
        this.notifyGainService = notifyGainService;
        this.notifyLikeService = notifyLikeService;
        this.notifyResourceService = notifyResourceService;
    }
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "notify.follow", durable = "true"),
            exchange = @Exchange(name = "message.direct", type = ExchangeTypes.DIRECT),
            key = {"notify.follow"}))
    public void listenFollow(NotifyFollow follow){
        System.out.println("消息："+follow.toString());
        notifyFollowService.save(follow);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "notify.comment", durable = "true"),
            exchange = @Exchange(name = "message.direct", type = ExchangeTypes.DIRECT),
            key = {"notify.comment"}))
    public void listenComment(NotifyComment comment){
        System.out.println("消息："+comment.toString());
        notifyCommentService.save(comment);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "notify.event", durable = "true"),
            exchange = @Exchange(name = "message.direct", type = ExchangeTypes.DIRECT),
            key = {"notify.event"}))
    public void listenEvent(NotifyEvent event){
        System.out.println("消息："+event.toString());
        notifyEventService.save(event);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "notify.gain", durable = "true"),
            exchange = @Exchange(name = "message.direct", type = ExchangeTypes.DIRECT),
            key = {"notify.gain"}))
    public void listenGain(NotifyGain gain){
        System.out.println("消息："+gain.toString());
        notifyGainService.save(gain);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "notify.like", durable = "true"),
            exchange = @Exchange(name = "message.direct", type = ExchangeTypes.DIRECT),
            key = {"notify.like"}))
    public void listenLike(NotifyLike like){
        System.out.println("消息："+like.toString());
        notifyLikeService.save(like);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "notify.resource", durable = "true"),
            exchange = @Exchange(name = "message.direct", type = ExchangeTypes.DIRECT),
            key = {"notify.resource"}))
    public void listenResource(NotifyResource resource){
        System.out.println("消息："+resource.toString());
        notifyResourceService.save(resource);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "message.push", durable = "true"),
            exchange = @Exchange(name = "message.direct", type = ExchangeTypes.DIRECT),
            key = {"message.push"}))
    public void listenPush(NotifyPush push){
        System.out.println("消息："+push.toString());
        var userChannel = UserChannelRelation.get(push.getUserId());

            if (userChannel != null) {
                if (push.getType().equals("like")){
                    webSocketServer.sendMessage(MsgActionEnum.BUSINESS.type, "SERVER", NotifyHandler.createNotifyMsgBody("1"), userChannel);
                }
                if (push.getType().equals("comment")){
                    webSocketServer.sendMessage(MsgActionEnum.BUSINESS.type, "SERVER", NotifyHandler.createNotifyMsgBody("2"), userChannel);
                }
                if (push.getType().equals("follow")){
                    webSocketServer.sendMessage(MsgActionEnum.BUSINESS.type, "SERVER", NotifyHandler.createNotifyMsgBody("3"), userChannel);
                }
            }
    }

}
