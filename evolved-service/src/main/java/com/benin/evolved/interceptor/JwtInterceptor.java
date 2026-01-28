package com.benin.evolved.interceptor;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.hutool.jwt.JWT;
import com.benin.evolved.common.ErrorCode;
import com.benin.evolved.common.ResultUtils;
import com.benin.evolved.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * @Author Benin
 * @Description
 * @Since 2024/2/23 21:24
 */
@Slf4j
public class JwtInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        log.info(request.getRequestURI());
        String token = request.getHeader("Authorization");
        // todo redis 黑名单校验
        if(!StringUtils.hasLength(token)){
            log.info("Empty Token");
            var error = ResultUtils.error(ErrorCode.NO_AUTH_ERROR);
            String notLogin = JSONUtil.toJsonStr(error);
            response.setContentType("application/json");
            response.getWriter().write(notLogin);
            return false;
        }

        if (!JwtUtils.checkToken(token)) {
            log.info("Wrong Token");
            var error = ResultUtils.error(ErrorCode.NO_AUTH_ERROR);
            String notLogin = JSONUtil.toJsonStr(error);
            response.setContentType("application/json");
            response.getWriter().write(notLogin);
            return false;
        }
        return true;
    }
}
