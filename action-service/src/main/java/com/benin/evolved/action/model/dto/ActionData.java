package com.benin.evolved.action.model.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.benin.evolved.common.annotation.AutoResultMap;
import lombok.Data;

/**
 * @Author Benin
 * @Description
 * @Since 2024/5/3 17:02
 */
@Data
@AutoResultMap
public class ActionData {
    @TableId(value = "id", type = IdType.NONE)
    private Long id;
    private Long userId;
    private Long targetId;
    private Integer value;
}
