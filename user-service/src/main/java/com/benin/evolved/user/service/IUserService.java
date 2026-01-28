package com.benin.evolved.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.benin.evolved.common.model.JwtUser;
import com.benin.evolved.user.model.dto.flow.FlowUser;
import com.benin.evolved.user.model.dto.user.RealAuth;
import com.benin.evolved.user.model.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.benin.evolved.user.model.vo.user.LoginUserVO;
import com.benin.evolved.user.model.vo.user.UserInfoVO;
import com.benin.evolved.user.model.vo.user.UserItemVO;
import jakarta.servlet.http.HttpServletRequest;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author benin
 * @since 2024-02-23
 */
public interface IUserService extends IService<User> {
    List<UserItemVO> searchByName(IPage page, String query);
    LoginUserVO loginBySms(String mobile,HttpServletRequest request);
    LoginUserVO loginByAccount(String userAccount, String userPassword, HttpServletRequest request);
    LoginUserVO getLoginUserVO(User user);
    Boolean joinUniversity(Long userId, int uniId);
    UserInfoVO getUserInfo(Long userId, String type,Long requestUserId);
    Boolean editUserName(Long userId,String userName);
    Boolean editUserPassword(Long userId,String userPassword);
    Boolean editUserGender(Long userId,int gender);
    Boolean editUserBio(Long userId,String bio);
    Boolean submitAuth(RealAuth realAuth, HttpServletRequest request);
    List<FlowUser> listFlowUser(HashSet<Long> userIds);
    FlowUser getFlowUser(Long userIds);
}
