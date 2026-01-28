package com.benin.evolved.service.impl;

import com.benin.evolved.model.entity.SearchHistory;
import com.benin.evolved.mapper.SearchHistoryMapper;
import com.benin.evolved.service.ISearchHistoryService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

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
