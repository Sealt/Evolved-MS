package com.benin.evolved.gateway.filter;

import cn.hutool.json.JSONUtil;
import com.benin.evolved.gateway.auth.JwtUser;
import com.benin.evolved.gateway.auth.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.CollectionUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @Author Benin
 * @Description
 * @Since 2024/12/11 11:31
 */
@Component
@RequiredArgsConstructor
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private final JwtUtils jwtUtils;
    private final List<String> excludeUrls = new ArrayList<>(Arrays.asList("/evolve/api/user/getSms", "/evolve/api/user/login**", "/evolve/doc.html"));
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 1.获取Request
        ServerHttpRequest request = exchange.getRequest();
        // 2.判断是否不需要拦截
        if (!antPathMatcher.match("/evolve/api/**", request.getPath().toString())) {
            return chain.filter(exchange);
        }
        if (isExclude(request.getPath().toString())) {
            return chain.filter(exchange);
        }
        // 3.获取请求头中的token
        String token = null;
        List<String> headers = request.getHeaders().get("Authorization");
        if (!CollectionUtils.isEmpty(headers)) {
            token = headers.get(0);
        }
        // 4.校验并解析token
        JwtUser user = null;
        try {
            user = jwtUtils.decodeToken(token);
        } catch (Exception e) {
            // 如果无效，拦截
            ServerHttpResponse response = exchange.getResponse();
            response.setRawStatusCode(401);
            return response.setComplete();
        }

        // 5.如果有效，传递用户信息
        String userInfo = JSONUtil.toJsonStr(user);
        ServerWebExchange ex = exchange.mutate().request(b -> b.header("userInfo", userInfo)).build();
        // 6.放行
        return chain.filter(ex);
    }

    private boolean isExclude(String antPath) {
        for (String pathPattern : excludeUrls) {
            if (antPathMatcher.match(pathPattern, antPath)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int getOrder() {
        return 0;
    }
}