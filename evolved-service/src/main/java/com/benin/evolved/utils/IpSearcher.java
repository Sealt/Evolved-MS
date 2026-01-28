package com.benin.evolved.utils;

import lombok.extern.slf4j.Slf4j;
import org.lionsoul.ip2region.xdb.Searcher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.ContextStartedEvent;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * @Author Benin
 * @Description
 * @Since 2024/5/21 23:31
 */
@Component
@Slf4j
public class IpSearcher implements ApplicationListener<ContextRefreshedEvent> {
    private final String dbPath;
    private Searcher searcher;

    public IpSearcher(@Value("${ip2region.db.path}") String dbPath) {
        this.dbPath = dbPath;
    }

    public String search(String ip) throws Exception {
        return searcher.search(ip);
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 1、从 dbPath 加载整个 xdb 到内存。
        byte[] cBuff;
        try {
            cBuff = Searcher.loadContentFromFile(dbPath);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        try {
            searcher = Searcher.newWithBuffer(cBuff);
            log.info("IP searcher loaded successfully");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}