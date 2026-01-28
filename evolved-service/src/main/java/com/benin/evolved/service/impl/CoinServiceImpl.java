package com.benin.evolved.service.impl;

import com.benin.evolved.model.entity.Coin;
import com.benin.evolved.mapper.CoinMapper;
import com.benin.evolved.service.ICoinService;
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
