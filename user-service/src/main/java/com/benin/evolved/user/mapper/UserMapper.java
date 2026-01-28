package com.benin.evolved.user.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.benin.evolved.user.model.dto.flow.FlowUser;
import com.benin.evolved.user.model.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.benin.evolved.user.model.vo.user.UserItemVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface UserMapper extends BaseMapper<User> {
    @Select("<script> select id,userName,avatar,realAuth from user where id in " +
            "<foreach collection='userIds' item='userId' index='index' open='(' separator=',' close=')'>" +
            "#{userId}" +
            "</foreach>" +
            "</script>")
    @ResultMap("auto.mybatis-plus_FlowUser")
    List<FlowUser> listFlowUser(@Param("userIds") HashSet<Long> userIds);

    @Select("select id,userName,avatar,realAuth from user where id = #{userId}")
    @ResultMap("auto.mybatis-plus_FlowUser")
    FlowUser getFlowUser(@Param("userId") Long userId);

    @Select("select id,userName,avatar,bio,gender,lastLoginTime as createTime from user where userName like CONCAT('%',#{query},'%')")
    @ResultMap("auto.mybatis-plus_UserItemVO")
    List<UserItemVO> searchUserByName(IPage<UserItemVO> page, String query);
}
