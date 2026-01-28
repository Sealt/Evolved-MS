package com.benin.evolved.post.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.benin.evolved.post.mapper.SearchHistoryMapper;
import com.benin.evolved.post.model.entity.SearchHistory;
import com.benin.evolved.post.service.ISearchHistoryService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
@Service
public class SearchHistoryServiceImpl extends ServiceImpl<SearchHistoryMapper, SearchHistory> implements ISearchHistoryService {

    @Override
    public List<String> getHotSearchHistory() {
        return this.baseMapper.getHotSearch();
    }
}
