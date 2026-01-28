package com.benin.evolved.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.benin.evolved.user.model.entity.UserFollow;
import com.benin.evolved.user.model.vo.user.UserItemVO;


import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface IUserFollowService extends IService<UserFollow> {
    List<UserItemVO> getFollowList(int size, int current, Long id);
    List<UserItemVO> getFansList(int size,int current,Long id);
    int getFansCount(Long id);
    int getFollowCount(Long id);

}
