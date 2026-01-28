package com.benin.evolved.common.model.enums;

import org.apache.commons.lang3.ObjectUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author Benin
 * @Description
 * @Since 2024/2/23 19:48
 */
public enum UserPermissionEnum {

    PUBLISH("发布", "publish"),
    COMMENT("评论", "comment"),
    GET("获取","get"),
    MANAGER("管理员", "manager"),
    EVENTER("事件管理","eventer"),
    PROJECTER("项目管理","projecter"),
    BAN("禁用", "ban");

    private final String text;

    private final String value;

    UserPermissionEnum(String text, String value) {
        this.text = text;
        this.value = value;
    }

    /**
     * 获取值列表
     *
     * @return
     */
    public static List<String> getValues() {
        return Arrays.stream(values()).map(item -> item.value).collect(Collectors.toList());
    }

    /**
     * 根据 value 获取枚举
     *
     * @param value
     * @return
     */
    public static UserPermissionEnum getEnumByValue(String value) {
        if (ObjectUtils.isEmpty(value)) {
            return null;
        }
        for (UserPermissionEnum anEnum : UserPermissionEnum.values()) {
            if (anEnum.value.equals(value)) {
                return anEnum;
            }
        }
        return null;
    }

    public String getValue() {
        return value;
    }

    public String getText() {
        return text;
    }
}
