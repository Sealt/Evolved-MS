package com.benin.evolved.message.model.dto.flow;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.benin.evolved.common.annotation.AutoResultMap;
import com.benin.evolved.common.handler.FilePrefixHandler;
import com.benin.evolved.message.model.vo.user.RealAuthVO;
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
    private Long id;
    private String userName;
    @TableField(typeHandler = FilePrefixHandler.class)
    private String avatar;
    @TableField(typeHandler = JacksonTypeHandler.class)
    private RealAuthVO realAuth;
}
