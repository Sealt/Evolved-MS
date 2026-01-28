package com.benin.evolved.service;

import com.benin.evolved.model.dto.flow.FlowEvent;
import com.benin.evolved.model.entity.Event;
import com.baomidou.mybatisplus.extension.service.IService;
import com.benin.evolved.model.vo.publish.EventItemVO;

import java.util.List;
import java.util.Set;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface IEventService extends IService<Event> {
    List<EventItemVO> listItemVO(String query);
    List<FlowEvent> listFlowEvent(Set<Long> eventIds);

    FlowEvent getFlowEvent(Long eventId);
}
