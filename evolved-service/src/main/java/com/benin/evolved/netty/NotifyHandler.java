package com.benin.evolved.netty;

import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.benin.evolved.model.dto.notify.MessageBody;
import com.benin.evolved.model.dto.notify.MessageDTO;
import com.benin.evolved.model.entity.Chat;
import com.benin.evolved.model.entity.Message;
import com.benin.evolved.netty.entity.MessageEnums;
import com.benin.evolved.netty.entity.PushMessageData;
import com.benin.evolved.netty.entity.UserWebsocketSalt;
import com.benin.evolved.netty.entity.WsDataContent;
import com.benin.evolved.service.IChatService;
import com.benin.evolved.service.IMessageService;
import com.benin.evolved.utils.JwtUtils;
import com.benin.evolved.utils.OMUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.util.concurrent.GlobalEventExecutor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/18 20:31
 */
@Slf4j
public class NotifyHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

    /**
     * 管理所有客户端的channel通道
     */
    public static ChannelGroup clients = new DefaultChannelGroup(GlobalEventExecutor.INSTANCE);

    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, TextWebSocketFrame textWebSocketFrame) throws Exception {
        //获取客户端传输过来的消息
        String content = textWebSocketFrame.text();
        Channel currentChannel = channelHandlerContext.channel();
        try {
            //将消息转换成pojo
            WsDataContent wsDataContent = JSONUtil.toBean(content, WsDataContent.class);
            if (wsDataContent == null) {
                throw new RuntimeException("连接请求参数错误！");
            }
            Integer action = wsDataContent.getAction();
            String msgId = wsDataContent.getMsgId();
            //判断消息类型，根据不同的类型来处理不同的业务
            if (action.equals(MsgActionEnum.CONNECT.type)) {
                //当Websocket第一次建立的时候，初始化Channel，把Channel和userId关联起来
                UserWebsocketSalt userWebsocketSalt = wsDataContent.getSalt();
                if (userWebsocketSalt == null || userWebsocketSalt.getUserId() == null) {
                    //主动断开连接
                    writeAndFlushResponse(MsgActionEnum.BREAK_OFF.type, msgId, createKickMsgBody(), currentChannel);
                    log.info("某请求连接失败");
                    return;
                }
                if (!JwtUtils.checkToken(userWebsocketSalt.getLoginLabel())) {
                    //Token过期，主动断开连接
                    writeAndFlushResponse(MsgActionEnum.BUSINESS.type, msgId, createKickMsgBody(), currentChannel);
                    log.info("某请求连接失败");
                    return;
                }
                Long userId = userWebsocketSalt.getUserId();
                //我们用loginLabel 标签结合长连接消息来做单点登录，踢设备下线，可以忽略中间的业务代码，这里主要是处理将userId于Channel绑定，存在Map中  -》UserChannelRelation.put(userId, currentChannel)
                String loginLabel = userWebsocketSalt.getLoginLabel();
                Channel existChannel = UserChannelRelation.get(userId);
                // TODO REDIS 接入实现验证单点
                UserChannelRelation.put(userId, currentChannel);
                writeAndFlushResponse(MsgActionEnum.MESSAGE_SIGN.type, msgId, "login_ok", currentChannel);
                log.info(userId + "加入连接");
            } else if (action.equals(MsgActionEnum.KEEPALIVE.type)) {
                //心跳类型的消息
                log.info("收到来自Channel为{}的心跳包......", currentChannel);
                writeAndFlushResponse(MsgActionEnum.MESSAGE_SIGN.type, msgId, null, currentChannel);
            } else if (action.equals(MsgActionEnum.PUSH_CHAT_MESSAGE.type)) {
                MessageDTO messageDTO = JSONUtil.toBean(wsDataContent.getData(), MessageDTO.class);
                //发送消息给某人
                IChatService chatService = SpringUtil.getBean("chatServiceImpl");
                IMessageService messageService = SpringUtil.getBean("messageServiceImpl");
                var existChat = chatService.getOne(Wrappers.lambdaQuery(Chat.class).eq(Chat::getFromUid, messageDTO.getFromUid()).eq(Chat::getToUid, messageDTO.getToUid()).or().eq(Chat::getFromUid, messageDTO.getToUid()).eq(Chat::getToUid, messageDTO.getFromUid()));
                if (existChat == null) {
                    Chat chat = new Chat();
                    chat.setFromUid(messageDTO.getFromUid());
                    chat.setToUid(messageDTO.getToUid());
                    chatService.save(chat);
                    existChat = chat;
                }
                Message message = new Message();
                message.setChatId(existChat.getId());
                message.setFromUid(messageDTO.getFromUid());
                message.setTyped("text");
                message.setBody(messageDTO.getBody());
                message.setToUid(messageDTO.getToUid());
                message.setIsRead(0);
                messageService.save(message);
                existChat.setLastMsgNote(messageDTO.getBody().getText());
                existChat.setUpdateTime(message.getCreateTime());
                chatService.updateById(existChat);
                var targetUserChannel = UserChannelRelation.get(messageDTO.getToUid());
                if (targetUserChannel != null) {
                    writeAndFlushResponse(MsgActionEnum.PUSH_CHAT_MESSAGE.type, msgId, message, targetUserChannel);
                }
                writeAndFlushResponse(MsgActionEnum.MESSAGE_SIGN.type, msgId, "send_message_ok", currentChannel);
            } else if (action.equals(MsgActionEnum.READ_MESSAGE.type)) {
                IMessageService messageService = SpringUtil.getBean("messageServiceImpl");
                messageService.update(Wrappers.lambdaUpdate(Message.class).eq(Message::getId,wsDataContent.getData()).set(Message::getIsRead,1));
                writeAndFlushResponse(MsgActionEnum.MESSAGE_SIGN.type, msgId, "read_message_ok", currentChannel);
            } else {
                throw new RuntimeException("连接请求参数错误！");
            }
        } catch (Exception e) {
            log.info("当前连接出错！关闭当前Channel！");
            closeAndRemoveChannel(currentChannel);
            throw new RuntimeException(e);
        }
    }

    /**
     * 响应客户端
     */
    public static void writeAndFlushResponse(Integer action, String msgId, Object data, Channel channel) throws JsonProcessingException {
        WsDataContent wsDataContent = new WsDataContent();
        wsDataContent.setAction(action);
        wsDataContent.setMsgId(msgId);
        wsDataContent.setData(OMUtil.INSTANCE.getObjectMapper().writeValueAsString(data));
        channel.writeAndFlush(new TextWebSocketFrame(OMUtil.INSTANCE.getObjectMapper().writeValueAsString(wsDataContent)));
    }

    /**
     * 构建强制下线消息体
     *
     * @return
     */
    public static PushMessageData createKickMsgBody() {
        PushMessageData pushMessageData = new PushMessageData();
        pushMessageData.setMsgType(MessageEnums.MsgTp.ClientMsgTp.getId());
        pushMessageData.setMsgVariety(MessageEnums.ClientMsgTp.FORCED_OFFLINE.getCode());
        pushMessageData.setTime(LocalDateTime.now().toInstant(ZoneOffset.of("+8")).toEpochMilli());
        pushMessageData.setMsgBody(null);
        return pushMessageData;
    }

    /**
     * 构建派单消息体
     *
     * @return
     */
    public static PushMessageData createNotifyMsgBody(String notifyId) {
        PushMessageData pushMessageData = new PushMessageData();
        pushMessageData.setMsgType(MessageEnums.MsgTp.NotifyMsgTp.getId());
        switch (notifyId) {
            case "1":
                pushMessageData.setMsgVariety(MessageEnums.NotifyMsgTp.NEW_LIKE.getCode());
                break;
            case "2":
                pushMessageData.setMsgVariety(MessageEnums.NotifyMsgTp.NEW_COMMENT.getCode());
                break;
            case "3":
                pushMessageData.setMsgVariety(MessageEnums.NotifyMsgTp.NEW_FANS.getCode());
                break;
        }
        pushMessageData.setTime(LocalDateTime.now().toInstant(ZoneOffset.of("+8")).toEpochMilli());
        pushMessageData.setMsgBody(null);
        return pushMessageData;
    }

    /**
     * 当客户端连接服务端之后（打开连接）
     * 获取客户端的channel，并且放到ChannelGroup中去进行管理
     */
    @Override
    public void handlerAdded(ChannelHandlerContext ctx) throws Exception {
        log.info("客户端建立连接，Channel Id为:{}", ctx.channel().id().asShortText());
        clients.add(ctx.channel());
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
        //当触发handlerRemoved，ChannelGroup会自动移除对应客户端的channel
        Channel channel = ctx.channel();
        clients.remove(channel);
        UserChannelRelation.remove(channel);
        log.info("客户端断开连接，Channel Id为:{}", channel.id().asShortText());
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        //发生异常之后关闭连接（关闭channel），随后从ChannelGroup中移除
        Channel channel = ctx.channel();
        cause.printStackTrace();
        channel.close();
        clients.remove(channel);
        UserChannelRelation.remove(channel);
        log.info("连接发生异常，Channel Id为:{}", channel.id().asShortText());
    }

    /**
     * 关闭Channel
     *
     * @param channel
     */
    public static void closeAndRemoveChannel(Channel channel) {
        channel.close();
        clients.remove(channel);
    }
}

