package com.benin.evolved.action.model.vo.user;

import com.baomidou.mybatisplus.annotation.TableField;
import com.benin.evolved.common.annotation.AutoResultMap;
import com.benin.evolved.common.handler.FilePrefixHandler;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author Benin
 * @Description
 * @Since 2024/3/25 16:19
 */
@Data
@AutoResultMap
public class UserItemVO {
    private Long id;
    private String userName;
    @TableField(typeHandler = FilePrefixHandler.class)
    private String avatar;
    private String gender;
    private String bio;
    private LocalDateTime createTime;
}
