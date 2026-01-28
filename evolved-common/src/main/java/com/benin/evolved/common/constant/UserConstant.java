package com.benin.evolved.common.constant;

/**
 * @Author Benin
 * @Description
 * @Since 2024/2/23 18:01
 */
public interface UserConstant {

    /**
     * 用户登录态键
     */
    String USER_LOGIN_STATE = "user_login";

    //  region 权限

    /**
     * 默认角色
     */
    String DEFAULT_ROLE = "user";
    String EVENTER_ROLE = "eventer";
    String PROJECTER_ROLE = "projecter";

    /**
     * 管理员角色
     */
    String ADMIN_ROLE = "admin";
    String MANAGER_ROLE = "manager";

    /**
     * 被封号
     */
    String BAN_COMMENT = "banComment";
    String BAN_PUBLISH = "banPublish";
    String BAN_ALL = "banComment";
    String BAN = "ban";

    // endregion
}