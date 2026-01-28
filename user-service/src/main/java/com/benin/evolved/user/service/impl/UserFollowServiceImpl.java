package com.benin.evolved.user.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.benin.evolved.user.mapper.UserFollowMapper;
import com.benin.evolved.user.model.entity.UserFollow;
import com.benin.evolved.user.model.vo.user.UserItemVO;
import com.benin.evolved.user.service.IUserFollowService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
@Service
public class UserFollowServiceImpl extends ServiceImpl<UserFollowMapper, UserFollow> implements IUserFollowService {

    @Override
    public List<UserItemVO> getFollowList(int size, int current, Long id) {
        var page = new Page<UserItemVO>();
        page.setSize(size);
        page.setCurrent(current);
        return this.baseMapper.listFollowById(page,id);
    }

    @Override
    public List<UserItemVO> getFansList(int size,int current,Long id) {
        var page = new Page<UserItemVO>();
        page.setSize(size);
        page.setCurrent(current);
        return this.baseMapper.listFansById(page,id);
    }

    @Override
    public int getFansCount(Long id) {
        return 0;
    }

    @Override
    public int getFollowCount(Long id) {
        return 0;
    }
}
