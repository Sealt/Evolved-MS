package com.benin.evolved.common.utils;

import com.benin.evolved.common.model.JwtUser;

/**
 * @Author Benin
 * @Description
 * @Since 2024/12/11 13:14
 */
public class UserContext {
    private static final ThreadLocal<JwtUser> tl = new ThreadLocal<>();

    /**
     * 保存当前登录用户信息到ThreadLocal
     */
    public static void setUser(JwtUser jwtUser) {
        tl.set(jwtUser);
    }

    /**
     * 获取当前登录用户信息
     * @return 用户id
     */
    public static JwtUser getJwtUser() {
        return tl.get();
    }
    public static Long getUserId() {
        return tl.get().getId();
    }
    /**
     * 移除当前登录用户信息
     */
    public static void removeUser(){
        tl.remove();
    }
}
