package com.benin.evolved.user.model.vo.university;

import com.baomidou.mybatisplus.annotation.TableName;
import com.benin.evolved.common.annotation.AutoResultMap;
import lombok.Data;

/**
 * @Author Benin
 * @Description
 * @Since 2024/3/23 19:21
 */
@Data
@AutoResultMap
public class QueryUniversityVO {
    private Integer id;
    private String uniName;
}
