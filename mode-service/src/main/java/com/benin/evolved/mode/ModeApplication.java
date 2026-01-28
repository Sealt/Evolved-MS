package com.benin.evolved.mode;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@MapperScan("com.benin.evolved.mode.mapper")
@EnableAspectJAutoProxy(proxyTargetClass = true, exposeProxy = true)
public class ModeApplication {
    public static void main(String[] args) {
        SpringApplication.run(ModeApplication.class, args);
    }

}
