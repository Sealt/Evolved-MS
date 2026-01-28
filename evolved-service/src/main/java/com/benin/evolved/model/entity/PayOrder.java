package com.benin.evolved.model.entity;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;


import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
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
@TableName("pay_order")

public class PayOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    private String provider;

    private String providerPayType;

    private String platform;

    private Integer payStatus;

    private Integer typed;

    private Long orderId;

    private String transactionId;

    private Long userId;

    private String clientIp;

    private String openid;

    private String payDescription;

    private String errMsg;

    private Integer totalFee;

    private Integer refundFee;

    private Integer refundCount;

    private String providerAppid;

    private Integer userOrderSuccess;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private JSONObject custom;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private JSONObject originalData;

    private LocalDateTime createTime;

    private LocalDateTime payTime;

    private LocalDateTime notifyTime;

    private LocalDateTime cancelTime;

    private Integer isDelete;
}
