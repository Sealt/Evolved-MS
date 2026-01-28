package com.benin.evolved.message.model.dto.notify;

import lombok.Data;

import java.io.Serializable;

/**
 * @Author Benin
 * @Description
 * @Since 2024/12/13 18:50
 */
@Data
public class NotifyPush implements Serializable {
    Long userId;
    String type;
}
