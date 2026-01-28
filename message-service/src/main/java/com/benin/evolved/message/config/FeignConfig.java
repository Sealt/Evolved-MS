package com.benin.evolved.message.config;

import com.benin.evolved.common.utils.UserContext;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Author Benin
 * @Description
 * @Since 2024/12/11 16:20
 */
@Configuration
public class FeignConfig {
    @Bean
    public RequestInterceptor userIdRequestInterceptor(){
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate template) {
                // 获取登录用户
                if (UserContext.getJwtUser() != null) {
                    Long userId = UserContext.getUserId();
                    // 如果不为空则放入请求头中，传递给下游微服务
                    template.header("userId", userId.toString());
                }
            }
        };
    }
}
