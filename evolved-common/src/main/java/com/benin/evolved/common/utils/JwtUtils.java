package com.benin.evolved.common.utils;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.hutool.jwt.JWT;
import com.benin.evolved.common.exception.BusinessException;
import com.benin.evolved.common.model.ErrorCode;
import com.benin.evolved.common.model.JwtUser;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @Author Benin
 * @Description
 * @Since 2024/2/23 21:18
 */
@Component
public class JwtUtils {
    private static long expire = 604800;
    private static String secret = "evolve_benin";

    public static String generateToken(String subject) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expire * 1000);
        return JWT.create().setSubject(subject).setKey(secret.getBytes()).setExpiresAt(expiration).sign();
    }

    public static String generateCheckToken(String subject) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + 600000);
        return JWT.create().setSubject(subject).setKey(secret.getBytes()).setExpiresAt(expiration).sign();
    }

    public static Boolean checkToken(String token) {
        return JWT.of(token).setKey(secret.getBytes()).validate(0);
    }

    public static JwtUser decodeToken(String token) {
        JSONObject subject = JWT.of(token).getPayloads().getJSONObject("sub");
        JwtUser user = null;
        try {
            user = JSONUtil.toBean(subject, JwtUser.class);
            return user;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "token decode error");
        }
    }
}