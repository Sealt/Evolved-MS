package com.benin.evolved.message.model.dto.flow;

import com.baomidou.mybatisplus.annotation.TableField;
import com.benin.evolved.common.annotation.AutoResultMap;
import com.benin.evolved.common.handler.FilePrefixHandler;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/11 19:25
 */
@Data
@AutoResultMap
public class FlowEvent {
    private Long id;
    private String eventName;
    @TableField(typeHandler = FilePrefixHandler.class)
    private String icon;
    private String bio;
}
