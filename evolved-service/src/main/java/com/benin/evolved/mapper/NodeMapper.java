package com.benin.evolved.mapper;

import com.benin.evolved.model.dto.HotItem;
import com.benin.evolved.model.entity.Node;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface NodeMapper extends BaseMapper<Node> {
    @Select("select id,(starCount*2000+likeCount*3000+commentCount*3000+viewCount*2000) as value from node where publishTime >= #{dateTime} order by value desc")
    @ResultMap("auto.mybatis-plus_HotItem")
    List<HotItem> getHotItem(String dateTime);
}
