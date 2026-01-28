package com.benin.evolved.message.netty.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/18 20:32
 */
@Data
public class WsDataContent implements Serializable {

    private static final long serialVersionUID = 5128306466491454779L;

    /**
     * 消息类型
     */
    private Integer action;
    /**
     * msgId
     */
    private String msgId;
    /**
     * 发起连接需要的参数
     */
    private UserWebsocketSalt salt;
    /**
     * data
     */
    private String data;
}

