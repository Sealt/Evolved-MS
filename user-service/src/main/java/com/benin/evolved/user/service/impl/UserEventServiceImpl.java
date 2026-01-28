package com.benin.evolved.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.benin.evolved.user.mapper.UserEventMapper;
import com.benin.evolved.user.model.entity.UserEvent;
import com.benin.evolved.user.service.IUserEventService;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
@Service
public class UserEventServiceImpl extends ServiceImpl<UserEventMapper, UserEvent> implements IUserEventService {

}
