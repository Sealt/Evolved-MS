package com.benin.evolved.common.interceptor;

import cn.hutool.json.JSONUtil;
import com.benin.evolved.common.model.ErrorCode;
import com.benin.evolved.common.model.JwtUser;
import com.benin.evolved.common.utils.JwtUtils;
import com.benin.evolved.common.utils.ResultUtils;
import com.benin.evolved.common.utils.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * @Author Benin
 * @Description
 * @Since 2024/2/23 21:24
 */
public class UserInfoInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1.获取请求头中的用户信息
        String userInfo = request.getHeader("userInfo");
        // 2.判断是否为空
        if (StringUtils.isNotBlank(userInfo)) {
            // 不为空，保存到ThreadLocal
            UserContext.setUser(JSONUtil.toBean(userInfo, JwtUser.class));
        }
        // 3.放行
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 移除用户
        UserContext.removeUser();
    }
}
