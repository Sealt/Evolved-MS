package com.benin.evolved.service;

import com.benin.evolved.model.entity.SearchHistory;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface ISearchHistoryService extends IService<SearchHistory> {
    List<String> getHotSearchHistory();
}
