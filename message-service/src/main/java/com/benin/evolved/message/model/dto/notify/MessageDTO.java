package com.benin.evolved.message.model.dto.notify;

import lombok.Data;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/18 16:24
 */
@Data
public class MessageDTO {
    private Long toUid;
    private Long fromUid;
    private MessageBody body;
}
