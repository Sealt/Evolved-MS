package com.benin.evolved.message.websocket;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/18 20:32
 */
@Component
@Slf4j
public class NettyNIOServer implements ApplicationListener<ContextRefreshedEvent> {
    @Override
    public void onApplicationEvent(ContextRefreshedEvent contextRefreshedEvent) {
        if (contextRefreshedEvent.getApplicationContext().getParent() == null) {
            Thread nettyThread = new Thread(() -> {
                try {
                    WebSocketServer.getInstance().start();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            nettyThread.start();
        }
    }
}

