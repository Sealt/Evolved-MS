package com.benin.evolved.model.vo.user;

import com.baomidou.mybatisplus.annotation.TableField;
import com.benin.evolved.model.dto.user.RealAuth;
import lombok.Data;

/**
 * @Author Benin
 * @Description
 * @Since 2024/3/23 22:58
 */
@Data
public class UserInfoVO {
    private Long id;
    private String userName;
    private String mobile;
    private String email;
    private String avatar;
    private String bgImg;
    private String gender;
    private String bio;
    private String university;
    private int likes;
    private int score;
    private int coin;
    private int posts;
    private int follow;
    private int fans;
    private RealAuth realAuth;
    private Boolean isFollow;
    private String ipLocation;
}
