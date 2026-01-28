package com.benin.evolved.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.benin.evolved.post.model.entity.SearchHistory;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface SearchHistoryMapper extends BaseMapper<SearchHistory> {

    @Select("select content from search_history\n" +
            "group by content\n" +
            "order by count(*) limit 10")
    List<String> getHotSearch();
}
