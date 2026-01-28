package com.benin.evolved.user.model.vo.user;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.io.Serializable;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;

/**
 * @Author Benin
 * @Description
 * @Since 2024/2/23 22:24
 */
@Data
public class LoginUserVO implements Serializable {

    /**
     * 用户昵称
     */
    private Long id;

    /**
     * 用户头像
     */
    private String avatar;

    /**
     * 用户角色：user/admin/ban
     */
    private String[] userRole;

    /**
     * Token
     */
    private String loginToken;
    private Integer university;
    private static final long serialVersionUID = 1L;
}
