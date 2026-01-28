package com.benin.evolved.common.config;

import feign.Logger;
import org.springframework.context.annotation.Bean;

/**
 * @Author Benin
 * @Description
 * @Since 2024/12/11 9:47
 */
public class FeignLogConfig {
    @Bean
    public Logger.Level feignLogLevel(){
        return Logger.Level.FULL;
    }
}
