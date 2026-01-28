package com.benin.evolved.common.constant;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @Author Benin
 * @Description
 * @Since 2024/2/23 18:00
 */
@Component
public class FileConstant {
    /**
     * COS 访问地址
     * todo 需替换配置
     */
    public static String COS_HOST = "http://";
    public static String fileHost = "http://192.168.31.38:8080/evolve";
    public static String IMAGE_AVATAR = "avatar";
    public static String IMAGE_BGIMG = "bgimg";
    public static String IMAGE_AUTHFILE = "auth";
    public static String IMAGE_POST = "post";

    private static String staticFileHost;

    public static String getFileHost() {
        return fileHost;
    }
}