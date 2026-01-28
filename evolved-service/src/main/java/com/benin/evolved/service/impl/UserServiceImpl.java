package com.benin.evolved.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.benin.evolved.common.ErrorCode;
import com.benin.evolved.constant.FileConstant;
import com.benin.evolved.constant.StatusConstant;
import com.benin.evolved.exception.BusinessException;
import com.benin.evolved.mapper.*;
import com.benin.evolved.model.dto.JwtUser;
import com.benin.evolved.model.dto.flow.FlowUser;
import com.benin.evolved.model.dto.user.RealAuth;
import com.benin.evolved.model.entity.*;
import com.benin.evolved.model.vo.user.LoginUserVO;
import com.benin.evolved.model.vo.user.UserInfoVO;
import com.benin.evolved.model.vo.user.UserItemVO;
import com.benin.evolved.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.benin.evolved.utils.JwtUtils;
import com.benin.evolved.utils.NetUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.mahout.cf.taste.impl.recommender.ItemUserAverageRecommender;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author benin
 * @since 2024-02-23
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {
    private static final String SALT = "benin";
    @Resource
    private IUniversityService universityService;
    @Resource
    private IUserFollowService userFollowService;
    @Resource
    private ILikedService likedService;
    @Resource
    private InfoMapper infoMapper;
    @Resource
    private ResourceMapper resourceMapper;
    @Resource
    private NodeMapper nodeMapper;
    @Resource
    private CommentMapper commentMapper;
    @Resource
    private StarMapper starMapper;
    @Resource
    private IUserEventService userEventService;
    @Resource
    private IUserProjectService userProjectService;


    @Override
    public List<UserItemVO> searchByName(IPage page, String query) {

        return baseMapper.searchUserByName(page,query);
    }

    @Override
    public LoginUserVO loginBySms(String mobile, HttpServletRequest request) {
        // 判断注册还是登录
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("mobile", mobile);
        var loginUser = this.getOne(queryWrapper);
        if (loginUser != null) {
            // 更新登录时间
            UpdateWrapper<User> updateWrapper = new UpdateWrapper<>();
            updateWrapper.set("lastLoginTime", LocalDateTime.now()).set("lastLoginIp", NetUtils.getIpAddress(request)).eq("id", loginUser.getId());
            this.update(updateWrapper);
            // 直接登录获取信息
            return this.getLoginUserVO(loginUser);
        } else {
            // 注册新用户
            var newUser = new User();
            // 预设一个不重复的用户名
            var userNameStr = IdUtil.getSnowflakeNextIdStr();
            userNameStr = userNameStr.substring(userNameStr.length() - 9, userNameStr.length() - 1);
            while (this.getOne(new QueryWrapper<User>().eq("userName", userNameStr)) != null) {
                userNameStr = IdUtil.getSnowflakeNextIdStr();
                userNameStr = userNameStr.substring(userNameStr.length() - 9, userNameStr.length() - 1);
            }
            newUser.setUserName("学友" + userNameStr);
            newUser.setMobile(mobile);
            newUser.setGender(0);
            newUser.setUserRole(new String[]{"user"});
            newUser.setUserStatus(0);
            newUser.setUniversity(0);
            newUser.setAvatar("/res/userAvatar.png");
            newUser.setBgImg("/res/userBgImg.jpg");
            newUser.setLastLoginTime(LocalDateTime.now());
            newUser.setLastLoginIp(NetUtils.getIpAddress(request));

            if (this.save(newUser)) {
                var okUser = this.getOne(queryWrapper);
                return this.getLoginUserVO(okUser);
            }
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "注册失败");
        }
    }

    @Override
    public LoginUserVO loginByAccount(String userAccount, String userPassword, HttpServletRequest request) {
        // 1. 校验
        if (StringUtils.isAnyBlank(userAccount, userPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (userAccount.length() < 5) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户名不规范");
        }
        if (userPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码不规范");
        }
        // 2. 加密
        String encryptPassword = DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());
        // 查询用户是否存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userPassword", encryptPassword);
        queryWrapper.and(wrapper -> wrapper.eq("userName", userAccount).or().eq("mobile", userAccount));
        User user = this.baseMapper.selectOne(queryWrapper);
        // 用户不存在
        if (user == null) {
            log.info("user login failed, userAccount cannot match userPassword");
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户不存在或密码错误");
        }
        // 3. 记录用户的登录态 Token每次识别
        // 更新登录时间
        UpdateWrapper<User> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("lastLoginTime", LocalDateTime.now()).set("lastLoginIp", NetUtils.getIpAddress(request)).eq("id", user.getId());
        this.update(updateWrapper);
        return this.getLoginUserVO(user);
    }

    @Override
    public JwtUser getLoginUser(HttpServletRequest request) {
        // 先判断是否已登录
        var jwtUser = JwtUtils.decodeToken(request.getHeader("Authorization"));

        // 从数据库查询（追求性能的话可以注释，直接走缓存）todo
//        long userId = jwtUser.getId();
//        var currentUser = this.getById(userId);
//        if (currentUser == null) {
//            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
//        }
        return jwtUser;
    }

    @Override
    public LoginUserVO getLoginUserVO(User user) {
        if (user == null) {
            return null;
        }
        if (user.getUserStatus() != 0) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR, "账号状态异常");
        }
        LoginUserVO loginUserVO = new LoginUserVO();
        BeanUtils.copyProperties(user, loginUserVO);
        var jwtUser = new JwtUser();
        jwtUser.setId(loginUserVO.getId());
        jwtUser.setUserRole(loginUserVO.getUserRole());
        var res = JSONUtil.toJsonStr(jwtUser);
        loginUserVO.setLoginToken(JwtUtils.generateToken(res));
        loginUserVO.setAvatar(loginUserVO.getAvatar());
        return loginUserVO;
    }

    @Override
    public Boolean joinUniversity(Long userId, int uniId) {
        // 校验uniId是否有效
        if (universityService.getById(uniId) == null)
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "大学信息不规范");
        UpdateWrapper<User> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("university", uniId).eq("id", userId);
        if (!this.update(updateWrapper))
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "加入大学失败");
        return true;
    }

    @Override
    public UserInfoVO getUserInfo(Long userId, String type,Long requestUserId) {
        var user = this.getById(userId);
        var userInfoVo = new UserInfoVO();
        // 判断 type
        if(type.equals("avatar")){
            userInfoVo.setAvatar(user.getAvatar());
            return userInfoVo;
        }
        if (type.equals("account")){
            userInfoVo.setUserName(user.getUserName());
            userInfoVo.setMobile(user.getMobile());
            userInfoVo.setEmail(user.getEmail());
            return userInfoVo;
        }
        if (type.equals("auth")){
            userInfoVo.setRealAuth(user.getRealAuth());
            userInfoVo.setUniversity(universityService.getById(user.getUniversity()).getUniName());
            return userInfoVo;
        }
        if (type.equals("data")){
            userInfoVo.setAvatar(user.getAvatar());
            userInfoVo.setBgImg(user.getBgImg());
            userInfoVo.setUniversity(universityService.getById(user.getUniversity()).getUniName());
            switch (user.getGender()) {
                case 1:
                    userInfoVo.setGender("男");
                    break;
                case 2:
                    userInfoVo.setGender("女");
                    break;
                default:
                    userInfoVo.setGender("保密");
            }
            userInfoVo.setUserName(user.getUserName());
            userInfoVo.setBio(user.getBio());
            return userInfoVo;
        }
        if (type.equals("me")){
            userInfoVo.setAvatar(user.getAvatar());
            userInfoVo.setUserName(user.getUserName());
            userInfoVo.setCoin(user.getCoin());
            userInfoVo.setScore(user.getScore());
            // setPostCount
            var infoCount = infoMapper.selectCount(Wrappers.lambdaQuery(Info.class).eq(Info::getUserId, userId));
            var resourceCount = resourceMapper.selectCount(Wrappers.lambdaQuery(com.benin.evolved.model.entity.Resource.class).eq(com.benin.evolved.model.entity.Resource::getUserId, userId));
            userInfoVo.setPosts((int)(infoCount + resourceCount));
            // setFollowCount
            userInfoVo.setFollow((int) userFollowService.count(Wrappers.lambdaQuery(UserFollow.class).eq(UserFollow::getFollowUid, userId)));
            userInfoVo.setFans((int) userFollowService.count(Wrappers.lambdaQuery(UserFollow.class).eq(UserFollow::getFriendUid, userId)));
            if (!Objects.equals(requestUserId, userId)) {
                userInfoVo.setIsFollow(userFollowService.count(Wrappers.lambdaQuery(UserFollow.class).eq(UserFollow::getFollowUid, requestUserId).eq(UserFollow::getFriendUid, userId)) != 0 ? true : null);
            }
            return userInfoVo;
        }
        if (type.equals("all")){
            BeanUtils.copyProperties(user, userInfoVo);
            var newRealAuth = new RealAuth();
            if (user.getRealAuth() == null){
                userInfoVo.setRealAuth(null);
            } else {
                newRealAuth.setStatus(user.getRealAuth().getStatus());
                newRealAuth.setCollage(user.getRealAuth().getCollage());
                newRealAuth.setFileUrl(null);
                userInfoVo.setRealAuth(newRealAuth);
            }

            userInfoVo.setMobile(null);
            userInfoVo.setEmail(null);
            // setIp
            userInfoVo.setIpLocation(NetUtils.getIPText(NetUtils.searchIP(user.getLastLoginIp())));
            // setPostCount
            var infoCount = infoMapper.selectCount(Wrappers.lambdaQuery(Info.class).eq(Info::getUserId, userId));
            var resourceCount = resourceMapper.selectCount(Wrappers.lambdaQuery(com.benin.evolved.model.entity.Resource.class).eq(com.benin.evolved.model.entity.Resource::getUserId, userId));
            userInfoVo.setPosts((int)(infoCount + resourceCount));
            // setLikes
            var infoIds = infoMapper.selectList(Wrappers.lambdaQuery(Info.class).eq(Info::getUserId, userId)).stream().map(Info::getId).toList();
            var resourceIds = resourceMapper.selectList(Wrappers.lambdaQuery(com.benin.evolved.model.entity.Resource.class).eq(com.benin.evolved.model.entity.Resource::getUserId, userId)).stream().map(com.benin.evolved.model.entity.Resource::getId).toList();
            var nodeIds = nodeMapper.selectList(Wrappers.lambdaQuery(Node.class).eq(Node::getUserId, userId)).stream().map(Node::getId).toList();
            var commentIds = commentMapper.selectList(Wrappers.lambdaQuery(Comment.class).eq(Comment::getUserId, userId)).stream().map(Comment::getId).toList();
            var targetIds = infoIds.stream().collect(Collectors.toList());
            targetIds.addAll(resourceIds);
            targetIds.addAll(nodeIds);
            targetIds.addAll(commentIds);
            if (targetIds.isEmpty()) {
                userInfoVo.setLikes(0);
            } else {
                var likedCount = likedService.count(Wrappers.lambdaQuery(Liked.class).in(Liked::getTargetId, targetIds));
                userInfoVo.setLikes((int) likedCount);
            }
            // setFollowCount
            userInfoVo.setFollow((int) userFollowService.count(Wrappers.lambdaQuery(UserFollow.class).eq(UserFollow::getFollowUid, userId)));
            userInfoVo.setFans((int) userFollowService.count(Wrappers.lambdaQuery(UserFollow.class).eq(UserFollow::getFriendUid, userId)));
            if (!Objects.equals(requestUserId, userId)) {
                userInfoVo.setIsFollow(userFollowService.count(Wrappers.lambdaQuery(UserFollow.class).eq(UserFollow::getFollowUid, requestUserId).eq(UserFollow::getFriendUid, userId)) != 0 ? true : null);
            }
            // gender university 更换字符
            switch (user.getGender()) {
                case 1:
                    userInfoVo.setGender("男");
                    break;
                case 2:
                    userInfoVo.setGender("女");
                    break;
                default:
                    userInfoVo.setGender("保密");
            }
            userInfoVo.setUniversity(null);
            if (userInfoVo.getRealAuth() != null) {
                userInfoVo.getRealAuth().setFileUrl(FileConstant.getFileHost() + userInfoVo.getRealAuth().getFileUrl());
            }

            return userInfoVo;
        }
        throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数错误");
    }

    @Override
    public Boolean editUserName(Long userId, String userName) {
        // 禁止数字开头
        if (userName.matches("^[0-9].*"))
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户名不规范");
        // 位数5-15
        if (userName.length() < 3 || userName.length() > 15)
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户名不规范");
        // 非法违禁词检查

        // 提交
        UpdateWrapper<User> updateWrapper = new UpdateWrapper();
        updateWrapper.set("userName", userName).eq("id", userId);
        if (!this.update(updateWrapper))
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "更改失败");
        // 更新改名日期
        this.update(Wrappers.lambdaUpdate(User.class).set(User::getUpdateTime, LocalDateTime.now()).eq(User::getId, userId));
        return true;
    }

    @Override
    public Boolean editUserPassword(Long userId, String userPassword) {
        // 检查是否包含数字、字符和特殊符号
        if (!userPassword.matches(".*[0-9].*") || !userPassword.matches(".*[a-zA-Z].*") || !userPassword.matches(".*[^a-zA-Z0-9].*"))
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码不规范");
        // 长度检查
        if (userPassword.length() < 8 || userPassword.length() > 16)
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码不规范");
        // 加密
        String encryptPassword = DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());
        // 提交
        UpdateWrapper<User> updateWrapper = new UpdateWrapper();
        updateWrapper.set("userPassword", encryptPassword).eq("id", userId);
        if (!this.update(updateWrapper))
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "更改失败");

        // 更新时间
        this.update(Wrappers.lambdaUpdate(User.class).set(User::getUpdateTime, LocalDateTime.now()).eq(User::getId, userId));
        return null;
    }

    @Override
    public Boolean editUserGender(Long userId, int gender) {
        // 检查gender数据是否合法 todo
        if (gender != 0 && gender != 1 && gender != 2)
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "性别信息不规范");
        // 提交
        UpdateWrapper<User> updateWrapper = new UpdateWrapper();
        updateWrapper.set("gender", gender).eq("id", userId);
        if (!this.update(updateWrapper))
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "更改失败");
        // 更新时间
        this.update(Wrappers.lambdaUpdate(User.class).set(User::getUpdateTime, LocalDateTime.now()).eq(User::getId, userId));
        return null;
    }

    @Override
    public Boolean editUserBio(Long userId, String bio) {
        // 检查bio长度、违禁词 todo
        if (bio.length() > 60)
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "个性签名不规范");
        // 提交
        UpdateWrapper<User> updateWrapper = new UpdateWrapper();
        updateWrapper.set("bio", bio).eq("id", userId);
        if (!this.update(updateWrapper))
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "更改失败");
        // 更新时间
        this.update(Wrappers.lambdaUpdate(User.class).set(User::getUpdateTime, LocalDateTime.now()).eq(User::getId, userId));
        return null;
    }

    @Override
    public Boolean submitAuth(RealAuth realAuth, HttpServletRequest request) {
        // 信息检查
        if (!realAuth.getCampus().contains("校区")) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "校区信息不规范");
        }
        if(!realAuth.getCollage().contains("院")){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "学院信息不规范");
        }
        if (!(realAuth.getCardid().length() == 10))
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "学号信息不规范");
        // 提交审核状态
        realAuth.setStatus(StatusConstant.UNI_AUTH_REVIEW);
        var opUser = new User();
        opUser.setId(getLoginUser(request).getId());
        opUser.setRealAuth(realAuth);
        this.updateById(opUser);
        return null;
    }

    @Override
    public List<FlowUser> listFlowUser(Set<Long> userIds) {
        return this.baseMapper.listFlowUser(userIds);
    }

    @Override
    public FlowUser getFlowUser(Long userIds) {
        return this.baseMapper.getFlowUser(userIds);
    }
}
