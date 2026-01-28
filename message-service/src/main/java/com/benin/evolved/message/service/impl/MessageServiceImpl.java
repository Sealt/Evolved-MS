package com.benin.evolved.message.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.benin.evolved.message.mapper.MessageMapper;
import com.benin.evolved.message.model.entity.Message;
import com.benin.evolved.message.service.IMessageService;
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
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements IMessageService {

}
