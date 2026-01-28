package com.benin.evolved.service.impl;

import com.benin.evolved.model.entity.Chat;
import com.benin.evolved.mapper.ChatMapper;
import com.benin.evolved.service.IChatService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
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
public class ChatServiceImpl extends ServiceImpl<ChatMapper, Chat> implements IChatService {

}
