package com.benin.evolved.user.model.entity;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import java.time.LocalDateTime;


import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.benin.evolved.common.handler.FilePrefixHandler;
import com.benin.evolved.user.model.dto.user.RealAuth;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
@Getter
@Setter
@TableName(autoResultMap = true)
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    private String userName;

    private String userPassword;

    private String bio;

    private Integer gender;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private String[] userRole;

    private Integer userStatus;

    private Integer coin;

    private Integer score;

    private String mobile;
    // todo typehandler 处理前缀
    private String email;
    @TableField(typeHandler = FilePrefixHandler.class)
    private String avatar;
    @TableField(typeHandler = FilePrefixHandler.class)
    private String bgImg;

    private Integer university;

    private String wxUnionId;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private JSONObject wxOpenId;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private JSONObject thirdParty;

    private String userComment;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private RealAuth realAuth;

    private LocalDateTime registerTime;

    private LocalDateTime updateTime;

    private LocalDateTime lastLoginTime;

    private String lastLoginIp;

    private LocalDateTime lastEditNameTime;

    private Integer isDelete;
}
