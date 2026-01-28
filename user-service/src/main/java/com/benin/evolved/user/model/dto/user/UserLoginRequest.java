package com.benin.evolved.user.model.dto.user;

import lombok.Data;

import java.io.Serializable;

/**
 * @Author Benin
 * @Description
 * @Since 2024/2/23 22:40
 */
@Data
public class UserLoginRequest implements Serializable {

    private static final long serialVersionUID = 3191241716373120793L;

    private String userAccount;
    private String userPassword;
    private String code;
    private String mobile;
    private String uniId;
    private String scene;
}
