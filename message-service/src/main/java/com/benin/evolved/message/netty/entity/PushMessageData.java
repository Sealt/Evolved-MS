package com.benin.evolved.message.netty.entity;

import lombok.Data;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/18 21:21
 */
@Data
public class PushMessageData {
    private int msgType;
    private int msgVariety;
    private Long time;
    private String msgBody;
}
