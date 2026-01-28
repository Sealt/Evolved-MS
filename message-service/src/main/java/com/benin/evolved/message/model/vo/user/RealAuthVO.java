package com.benin.evolved.message.model.vo.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * @Author Benin
 * @Description
 * @Since 2024/3/23 22:53
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RealAuthVO {

    private int status; // 1 已认证 0 未认证 2待审核
    private String campus;
    private String collage;
}
