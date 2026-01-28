package com.benin.evolved.post.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.benin.evolved.post.model.entity.SearchHistory;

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
