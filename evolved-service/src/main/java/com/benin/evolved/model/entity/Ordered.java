package com.benin.evolved.model.entity;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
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

public class Ordered implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    private Long productId;

    private Integer typed;

    private String payType;

    private Integer totalFee;

    private Long userId;

    private String platform;

    private Integer orderStatus;

    private Integer isRefund;

    private Integer refundAmount;

    private Integer refundCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private LocalDateTime paidTime;

    private LocalDateTime refundTime;

    private String refundDesc;

    private String transactionId;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private JSONObject info;

    private Integer isDelete;
}
