package com.benin.evolved.websocket;

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/18 20:32
 */
@Component
public class NettyNIOServer implements ApplicationListener<ContextRefreshedEvent> {
    @Override
    public void onApplicationEvent(ContextRefreshedEvent contextRefreshedEvent) {
        try {
            WebSocketServer.getInstance().start();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}

