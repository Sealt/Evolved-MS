package com.benin.evolved.message.model.dto.notify;

import lombok.Data;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/18 22:16
 */
@Data
public class MessageBody {
    private String text;
    public MessageBody(String content){
        this.text=content;
    }
    public MessageBody(){}
}
