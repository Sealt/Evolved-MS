package com.benin.evolved.user.model.dto.user;

import cn.hutool.json.JSON;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author Benin
 * @Description
 * @Since 2024/3/22 21:22
 */
@Data
public class UserRequest {

    private Long id;
    private String infoType;
    private String userName;
    private int gender;
    private String bio;
    private String userPassword;
    private String checkToken;
}
