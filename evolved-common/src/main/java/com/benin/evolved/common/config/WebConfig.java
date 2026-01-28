package com.benin.evolved.common.config;

import com.benin.evolved.common.interceptor.UserInfoInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @Author Benin
 * @Description
 * @Since 2024/2/23 21:11
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Value("${web.uploadPath}")   //application.yml中配置的
    private String baseUploadPath;
    @Value("${spring.profiles.active}")
    private String active;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        if ("prod".equals(active)) {
            registry.addResourceHandler("/avatar/**", "/bgimg/**", "/auth/**", "/file/**", "/info/**", "/res/**", "/resource/**","/banner/**").
                    addResourceLocations("file:" + baseUploadPath + "avatar/",
                            "file:" + baseUploadPath + "bgimg\\",
                            "file:" + baseUploadPath + "auth\\",
                            "file:" + baseUploadPath + "info\\",
                            "file:" + baseUploadPath + "file\\",
                            "file:" + baseUploadPath + "res\\",
                            "file:" + baseUploadPath + "banner\\",
                            "file:" + baseUploadPath + "resource\\");
        }
        if ("dev".equals(active)) {
            registry.addResourceHandler("/avatar/**", "/bgimg/**", "/auth/**", "/file/**", "/info/**", "/res/**", "/resource/**","/banner/**").
                    addResourceLocations("file:" + baseUploadPath + "avatar/",
                            "file:" + baseUploadPath + "bgimg/",
                            "file:" + baseUploadPath + "auth/",
                            "file:" + baseUploadPath + "info/",
                            "file:" + baseUploadPath + "file/",
                            "file:" + baseUploadPath + "res/",
                            "file:" + baseUploadPath + "banner/",
                            "file:" + baseUploadPath + "resource/");
        }
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new UserInfoInterceptor());
    }
}