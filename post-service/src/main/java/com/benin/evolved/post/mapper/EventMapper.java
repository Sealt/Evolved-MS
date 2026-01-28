package com.benin.evolved.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.benin.evolved.post.model.dto.flow.FlowEvent;
import com.benin.evolved.post.model.entity.Event;
import com.benin.evolved.post.model.vo.publish.EventItemVO;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface EventMapper extends BaseMapper<Event> {

    @Select("select * from event where eventName like concat('%',#{query},'%')")
    @ResultMap("auto.mybatis-plus_EventItemVO")
    List<EventItemVO> listItemVO(String query);
    @Select("<script> select id,eventName,icon from event where id in " +
            "<foreach collection='eventIds' item='eventId' index='index' open='(' separator=',' close=')'>" +
            "#{eventId}" +
            "</foreach>" +
            "</script>")
    @ResultMap("auto.mybatis-plus_FlowEvent")
    List<FlowEvent> listFlowEvent(Set<Long> eventIds);

    @Select("select id,eventName,icon from event where id = #{eventId}")
    @ResultMap("auto.mybatis-plus_FlowEvent")
    FlowEvent getFlowEvent(Long eventId);


}
