package com.benin.evolved.service.impl;

import com.benin.evolved.model.dto.flow.FlowEvent;
import com.benin.evolved.model.entity.Event;
import com.benin.evolved.mapper.EventMapper;
import com.benin.evolved.model.vo.publish.EventItemVO;
import com.benin.evolved.service.IEventService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
@Service
public class EventServiceImpl extends ServiceImpl<EventMapper, Event> implements IEventService {
    public List<EventItemVO> listItemVO(String query){

        return this.baseMapper.listItemVO(query);
    }

    @Override
    public List<FlowEvent> listFlowEvent(Set<Long> eventIds) {
        return this.baseMapper.listFlowEvent(eventIds);
    }

    @Override
    public FlowEvent getFlowEvent(Long eventId) {

        return this.baseMapper.getFlowEvent(eventId);
    }
}
