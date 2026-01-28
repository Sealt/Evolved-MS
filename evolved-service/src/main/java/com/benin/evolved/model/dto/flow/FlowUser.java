package com.benin.evolved.model.dto.flow;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.benin.evolved.annotation.AutoResultMap;
import com.benin.evolved.handler.FilePrefixHandler;
import com.benin.evolved.model.dto.user.RealAuth;
import com.benin.evolved.model.vo.user.RealAuthVO;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/11 19:22
 */
@Data
@AutoResultMap
public class FlowUser {
    @JsonIgnore
    private Long id;
    private String userName;
    @TableField(typeHandler = FilePrefixHandler.class)
    private String avatar;
    @TableField(typeHandler = JacksonTypeHandler.class)
    private RealAuthVO realAuth;
}
