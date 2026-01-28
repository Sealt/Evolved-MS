package com.benin.evolved.model.vo.user;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.benin.evolved.annotation.AutoResultMap;
import com.benin.evolved.handler.FilePrefixHandler;
import com.benin.evolved.model.dto.user.RealAuth;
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
