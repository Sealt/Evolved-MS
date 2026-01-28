package com.benin.evolved.common;

import com.benin.evolved.constant.CommonConstant;
import lombok.Data;

import java.util.List;

/**
 * @Author Benin
 * @Description
 * @Since 2024/2/23 17:59
 */
@Data
public class PageResponse {

    /**
     * 当前页号
     */
    private long current;

    /**
     * 页面大小
     */
    private long pageSize;

    private long total;
    private List data;
}

