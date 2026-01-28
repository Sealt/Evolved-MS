package com.benin.evolved.message.netty.entity;

import lombok.Data;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/18 20:32
 */
@Data
public class UserWebsocketSalt {

    /**
     * userId
     */
    private Long userId;

    /**
     * loginLabel 当前登录标签
     */
    private String loginLabel;
}
