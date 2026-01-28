package com.benin.evolved.message.netty;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/18 20:31
 */
public enum MsgActionEnum {

    /**
     * Websocket消息类型，WsDataContent.action
     */
    CONNECT(1, "客户端初始化建立连接"),
    KEEPALIVE(2, "客户端保持心跳"),
    MESSAGE_SIGN(3, "客户端连接请求-服务端响应-消息签收"),
    BREAK_OFF(4, "服务端主动断开连接"),
    BUSINESS(5, "服务端主动推送业务消息"),
    PUSH_CHAT_MESSAGE(10, "发送消息给某人"),
    READ_MESSAGE(11, "发送消息给某人");

    public final Integer type;
    public final String content;

    MsgActionEnum(Integer type, String content) {
        this.type = type;
        this.content = content;
    }

    public Integer getType() {
        return type;
    }
}

