package com.benin.evolved.common.utils;

import org.apache.commons.lang3.StringUtils;

/**
 * @Author Benin
 * @Description
 * @Since 2024/2/23 17:56
 */
public class SqlUtils {

    /**
     * 校验排序字段是否合法（防止 SQL 注入）
     *
     * @param sortField
     * @return
     */
    public static boolean validSortField(String sortField) {
        if (StringUtils.isBlank(sortField)) {
            return false;
        }
        return !StringUtils.containsAny(sortField, "=", "(", ")", " ");
    }
}
