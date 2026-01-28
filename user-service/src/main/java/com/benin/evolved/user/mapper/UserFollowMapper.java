package com.benin.evolved.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.benin.evolved.user.model.entity.UserFollow;
import com.benin.evolved.user.model.vo.user.UserItemVO;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface UserFollowMapper extends BaseMapper<UserFollow> {
    @Select("select user.id,userName,avatar,bio,gender,createTime from user_follow left join user on user.id = user_follow.friendUid where followUid = #{userId}")
    @ResultMap("auto.mybatis-plus_UserItemVO")
    List<UserItemVO> listFollowById(IPage<UserItemVO> page, Long userId);

    @Select("select user.id,userName,avatar,bio,gender,createTime from user_follow left join user on user.id = user_follow.followUid where friendUid = #{userId}")
    @ResultMap("auto.mybatis-plus_UserItemVO")
    List<UserItemVO> listFansById(IPage<UserItemVO> page, Long userId);
}
