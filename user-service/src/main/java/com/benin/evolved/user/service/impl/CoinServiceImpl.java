package com.benin.evolved.user.service.impl;

import com.benin.evolved.user.model.entity.Coin;
import com.benin.evolved.user.mapper.CoinMapper;
import com.benin.evolved.user.service.ICoinService;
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
public class CoinServiceImpl extends ServiceImpl<CoinMapper, Coin> implements ICoinService {

}
