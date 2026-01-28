package com.benin.evolved.post.model.dto;

import com.benin.evolved.common.annotation.AutoResultMap;
import lombok.Data;

/**
 * @Author Benin
 * @Description
 * @Since 2024/5/5 20:42
 */
@Data
@AutoResultMap
public class HotItem {
    Long id;
    Long value;
    Long discuss;
}
