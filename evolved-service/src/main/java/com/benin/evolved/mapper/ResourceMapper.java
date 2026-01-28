package com.benin.evolved.mapper;

import com.benin.evolved.model.dto.HotItem;
import com.benin.evolved.model.entity.Resource;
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
public interface ResourceMapper extends BaseMapper<Resource> {
    @Select("select id,(starCount*2000+likeCount*3000+commentCount*3000+viewCount*2000) as value from resource where publishTime >= #{dateTime} order by value desc")
    @ResultMap("auto.mybatis-plus_HotItem")
    List<HotItem> getHotItem(String dateTime);

    @Select("select eventId as id,sum(commentCount) as discuss,count(*) as count,(sum(commentCount)*100+count(*)*1000) as value from resource where eventId is not null and publishTime >= #{dateTime} group by eventId")
    @ResultMap("auto.mybatis-plus_HotItem")
    List<HotItem> getEventHot(String dateTime);

    @Select("select projectId as id,sum(commentCount) as count,count(*) as discuss,(sum(commentCount)*100+count(*)*1000) as value from resource where projectId is not null and publishTime >= #{dateTime} group by projectId")
    @ResultMap("auto.mybatis-plus_HotItem")
    List<HotItem> getProjectHot(String dateTime);
}
