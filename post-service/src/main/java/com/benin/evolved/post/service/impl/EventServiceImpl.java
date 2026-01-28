package com.benin.evolved.post.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.benin.evolved.post.mapper.EventMapper;
import com.benin.evolved.post.model.entity.Event;
import com.benin.evolved.post.model.dto.flow.FlowEvent;
import com.benin.evolved.post.model.vo.publish.EventItemVO;
import com.benin.evolved.post.service.IEventService;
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
