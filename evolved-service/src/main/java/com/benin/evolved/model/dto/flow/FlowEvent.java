package com.benin.evolved.model.dto.flow;

import com.baomidou.mybatisplus.annotation.TableField;
import com.benin.evolved.annotation.AutoResultMap;
import com.benin.evolved.handler.FilePrefixHandler;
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
    @JsonIgnore
    private Long id;
    private String eventName;
    @TableField(typeHandler = FilePrefixHandler.class)
    private String icon;
    private String bio;
}
