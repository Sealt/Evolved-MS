package com.benin.evolved.message.netty;

import io.netty.channel.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/18 20:29
 */
public class UserChannelRelation {

    private static Logger logger = LoggerFactory.getLogger(UserChannelRelation.class);

    private static HashMap<Long, Channel> manager = new HashMap<>();

    public static void put(Long userId, Channel channel) {
        manager.put(userId, channel);
    }

    public static Channel get(Long userId) {
        return manager.get(userId);
    }

    public static void remove(Long userId) {
        manager.remove(userId);
    }

    public static void output() {
        for (HashMap.Entry<Long, Channel> entry : manager.entrySet()) {
            logger.info("UserId:{},ChannelId{}", entry.getKey(), entry.getValue().id().asLongText());
        }
    }

    /**
     * 移除Channel
     *
     * @param channel
     */
    public static void remove(Channel channel) {
        for (Map.Entry<Long, Channel> entry : manager.entrySet()) {
            if (entry.getValue().equals(channel)) {
                manager.remove(entry.getKey());
            }
        }
    }
}

