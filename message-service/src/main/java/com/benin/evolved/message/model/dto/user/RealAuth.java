package com.benin.evolved.message.model.dto.user;

import lombok.Data;

/**
 * @Author Benin
 * @Description
 * @Since 2024/3/23 22:53
 */
@Data
public class RealAuth {

    private int status; // 1 已认证 0 未认证 2待审核
    private String campus;
    private String collage;
    private String major;
    private String clazz; // Token 对比一致返回否则为null
    private String name; // Token 对比一致返回否则为null
    private String cardid; // Token 对比一致返回否则为null
    private String fileUrl;
}
