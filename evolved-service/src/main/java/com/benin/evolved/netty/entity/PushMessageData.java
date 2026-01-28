package com.benin.evolved.netty.entity;

import lombok.Data;

import java.time.LocalDateTime;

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
