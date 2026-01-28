package com.benin.evolved.user.controller;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.benin.evolved.common.model.BaseResponse;
import com.benin.evolved.common.model.ErrorCode;
import com.benin.evolved.common.model.JwtUser;
import com.benin.evolved.common.utils.ResultUtils;
import com.benin.evolved.common.constant.FileConstant;
import com.benin.evolved.common.exception.BusinessException;
import com.benin.evolved.common.utils.UserContext;
import com.benin.evolved.user.client.PostClient;
import com.benin.evolved.user.model.dto.flow.FlowUser;
import com.benin.evolved.user.model.dto.user.RealAuth;
import com.benin.evolved.user.model.dto.user.UserLoginRequest;
import com.benin.evolved.user.model.dto.user.UserRequest;
import com.benin.evolved.user.model.entity.*;
import com.benin.evolved.user.model.vo.user.LoginUserVO;
import com.benin.evolved.user.model.vo.user.UserInfoVO;
import com.benin.evolved.user.service.*;
import com.benin.evolved.common.utils.JwtUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author benin
 * @since 2024-02-23
 */
@RestController
@Slf4j
@RequestMapping("/api/user")
public class UserController {
    @Resource
    private IUserService userService;
    @Resource
    private IVerifyCodeService verifyCodeService;
    @Resource
    private IUniversityService universityService;
    @Resource
    private IUserEventService userEventService;
    @Resource
    private IUserProjectService userProjectService;
    @Resource
    private IUserFollowService userFollowService;
    @Resource
    private PostClient postClient;

    @GetMapping("/getLoginUser")
    public BaseResponse getLoginUser() {
        return ResultUtils.success(UserContext.getJwtUser());
    }
    @PostMapping("/getSms")
    public BaseResponse getSms(@RequestBody UserLoginRequest userLoginRequest) {
        // 参数手机号传递给service创建一条新的验证码记录
        verifyCodeService.createVerifyCode(userLoginRequest.getMobile(), userLoginRequest.getScene());
        // 得到验证码，调用短信接口发送 todo

        // 返回成功获取验证码信息
        return ResultUtils.success("ok");

    }

    @PostMapping("/checkSms")
    public BaseResponse checkSms(@RequestBody UserLoginRequest userLoginRequest) {
        verifyCodeService.checkVerifyCode(userLoginRequest.getMobile(), userLoginRequest.getCode());
        return ResultUtils.success("ok");
    }

    @PostMapping("/loginBySms")
    public BaseResponse loginBySms(@RequestBody UserLoginRequest userLoginRequest, HttpServletRequest request) {
        // 校验验证码
        verifyCodeService.checkVerifyCode(userLoginRequest.getMobile(), userLoginRequest.getCode());
        // 注册或登录逻辑
        LoginUserVO loginUserVO = userService.loginBySms(userLoginRequest.getMobile(), request);
        return ResultUtils.success(loginUserVO);
    }

    @GetMapping("/getUniversity")
    public BaseResponse getUniversity(@RequestParam String query) {
        var data = universityService.listByQuery(query);
        return ResultUtils.success(data);
    }

    @GetMapping("/signWithUniversity")
    public BaseResponse signWithUniversity(@RequestParam int uniId, HttpServletRequest request) {
        userService.joinUniversity(UserContext.getUserId(), uniId);
        return ResultUtils.success(null);
    }

    @PostMapping("/logout")
    public BaseResponse logout(HttpServletRequest request) {
        // todo 拿出token放入黑名单
        return ResultUtils.success("ok");
    }

    @PostMapping("/loginByAccount")
    public BaseResponse<LoginUserVO> loginByAccount(@RequestBody UserLoginRequest userLoginRequest, HttpServletRequest request) {
        if (userLoginRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String userAccount = userLoginRequest.getUserAccount();
        String userPassword = userLoginRequest.getUserPassword();

        LoginUserVO loginUserVO = userService.loginByAccount(userAccount, userPassword, request);
        return ResultUtils.success(loginUserVO);
    }

    @PostMapping("/getUserInfo")
    public BaseResponse<UserInfoVO> getUserInfo(@RequestBody UserRequest userRequest, HttpServletRequest httpServletRequest) {
        var requestUserId = UserContext.getUserId();
        var user = userService.getUserInfo(userRequest.getId(), userRequest.getInfoType(), requestUserId);

        return ResultUtils.success(user);
    }

    @PostMapping("/editUserName")
    public BaseResponse editUserName(@RequestBody UserRequest userRequest, HttpServletRequest request) {
        userService.editUserName(UserContext.getUserId(), userRequest.getUserName());
        return ResultUtils.success(null);
    }

    @PostMapping("/editGender")
    public BaseResponse editGender(@RequestBody UserRequest userRequest, HttpServletRequest request) {
        userService.editUserGender(UserContext.getUserId(), userRequest.getGender());
        return ResultUtils.success(null);
    }

    @PostMapping("/editBio")
    public BaseResponse editBio(@RequestBody UserRequest userRequest, HttpServletRequest request) {
        userService.editUserBio(UserContext.getUserId(), userRequest.getBio());
        return ResultUtils.success(null);
    }

    @PostMapping("/editPassword")
    public BaseResponse editPassword(@RequestBody UserRequest userRequest, HttpServletRequest request) {
        if (!JwtUtils.checkToken(userRequest.getCheckToken()))
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        userService.editUserPassword(UserContext.getUserId(), userRequest.getUserPassword());
        // todo redis token黑名单
        return ResultUtils.success(null);
    }

    @PostMapping("/submitAuth")
    public BaseResponse submitAuth(@RequestParam("file") MultipartFile file, @RequestParam("info") String authInfo, HttpServletRequest request) {
        // 调用图片上传服务得到成功地址
        Long opUserId = UserContext.getUserId();
        String imageUrl = postClient.uploadImage(file, opUserId, FileConstant.IMAGE_AUTHFILE);
        // 处理认证数据
        var userAuth = JSONUtil.toBean(authInfo, RealAuth.class);
        userAuth.setFileUrl(imageUrl);
        userService.submitAuth(userAuth, request);
        return ResultUtils.success(null);
    }

    @PostMapping("/uploadAvatar")
    public BaseResponse uploadAvatar(@RequestParam("avatar") MultipartFile file, HttpServletRequest request) {
        // 调用图片上传服务得到成功地址
        Long opUserId = UserContext.getUserId();
        String imageUrl = postClient.uploadImage(file, opUserId, FileConstant.IMAGE_AVATAR);
        // 写入User数据库
        var user = new User();
        user.setId(opUserId);
        user.setAvatar(imageUrl);
        userService.updateById(user);
        return ResultUtils.success(FileConstant.getFileHost() + imageUrl);
    }

    @PostMapping("/uploadBgImg")
    public BaseResponse uploadBgImg(@RequestParam("bgimg") MultipartFile file, HttpServletRequest request) {
        // 调用图片上传服务得到成功地址
        Long opUserId = UserContext.getUserId();
        String imageUrl = postClient.uploadImage(file, opUserId, FileConstant.IMAGE_BGIMG);
        // 写入User数据库
        var user = new User();
        user.setId(opUserId);
        user.setBgImg(imageUrl);
        userService.updateById(user);
        return ResultUtils.success(FileConstant.getFileHost() + imageUrl);
    }

    @GetMapping("/getFollow")
    public BaseResponse getFollow(@RequestParam("size") int size, @RequestParam("current") int current, HttpServletRequest request) {
        var follow = userFollowService.getFollowList(size, current, UserContext.getUserId());
        return ResultUtils.success(follow);
    }

    @GetMapping("/getFans")
    public BaseResponse getFans(@RequestParam("size") int size, @RequestParam("current") int current, HttpServletRequest request) {
        var fans = userFollowService.getFansList(size, current, UserContext.getUserId());
        return ResultUtils.success(fans);
    }

    @GetMapping("/getUserEvent")
    public BaseResponse getUserEvent(HttpServletRequest request) {
        List<UserEvent> lists = userEventService.list(Wrappers.lambdaQuery(UserEvent.class).eq(UserEvent::getUserId, UserContext.getUserId()).orderByDesc(UserEvent::getCreateTime));
        Set<Long> longs = lists.stream().map(UserEvent::getEventId).collect(Collectors.toSet());
        if (longs.isEmpty()) {
            return ResultUtils.success(new ArrayList<>());
        }
        List<Event> events = postClient.listEvents(longs);
        return ResultUtils.success(events);
    }

    @GetMapping("/getUserProject")
    public BaseResponse getUserProject(HttpServletRequest request) {
        List<UserProject> lists = userProjectService.list(Wrappers.lambdaQuery(UserProject.class).eq(UserProject::getUserId, UserContext.getUserId()).orderByDesc(UserProject::getCreateTime));
        Set<Long> longs = lists.stream().map(UserProject::getProjecteId).collect(Collectors.toSet());
        if (longs.isEmpty()) {
            return ResultUtils.success(new ArrayList<>());
        }
        List<Project> projects = postClient.listProjects(longs);
        return ResultUtils.success(projects);
    }

    // FEIGN

    @PostMapping("/listUserEvent")
    public List<UserEvent> listUserEvent(HttpServletRequest request) {
        return userEventService.list(Wrappers.lambdaQuery(UserEvent.class).eq(UserEvent::getUserId, request.getHeader("userId")));
    }
    @PostMapping("/listUserEventInSet")
    public List<UserEvent> listUserEventInSet(@RequestBody HashSet<Long> ids,HttpServletRequest request) {
        return userEventService.list(Wrappers.lambdaQuery(UserEvent.class).in(UserEvent::getEventId, ids).eq(UserEvent::getUserId, request.getHeader("userId")));
    }
    @PostMapping("/listUserEventLimit")
    public List<UserEvent> listUserEventLimit(HttpServletRequest request) {
        return userEventService.list(Wrappers.lambdaQuery(UserEvent.class).eq(UserEvent::getUserId, request.getHeader("userId")).last("limit 4"));
    }

    @PostMapping("/listUserEventEqEid")
    public List<UserEvent> listUserEvent(@RequestBody Long eid) {
        return userEventService.list(Wrappers.lambdaQuery(UserEvent.class).eq(UserEvent::getEventId,eid));
    }

    @PostMapping("/listUserProject")
    public List<UserProject> listUserProject(HttpServletRequest request) {
        return userProjectService.list(Wrappers.lambdaQuery(UserProject.class).eq(UserProject::getUserId, request.getHeader("userId")));
    }
    @PostMapping("/listUserProjectInSet")
    public List<UserProject> listUserProjectInSet(@RequestBody HashSet<Long> ids,HttpServletRequest request) {
        return userProjectService.list(Wrappers.lambdaQuery(UserProject.class).in(UserProject::getProjecteId, ids).eq(UserProject::getUserId,request.getHeader("userId")));
    }
    @PostMapping("/eventIsFollow")
    public Long eventIsFollow(@RequestBody Long eid,HttpServletRequest request) {
        return userEventService.count(Wrappers.lambdaQuery(UserEvent.class).eq(UserEvent::getEventId, eid).eq(UserEvent::getUserId, request.getHeader("userId")));
    }

    @PostMapping("/countEventFollow")
    public Integer countEventFollow(@RequestBody Long eid) {
        return (int) userEventService.count(Wrappers.lambdaQuery(UserEvent.class).eq(UserEvent::getEventId, eid));
    }

    @PostMapping("/projectIsFollow")
    public Long projectIsFollow(@RequestBody Long pid,HttpServletRequest request) {
        return userProjectService.count(Wrappers.lambdaQuery(UserProject.class).eq(UserProject::getProjecteId, pid).eq(UserProject::getUserId, request.getHeader("userInfo")));
    }
    @PostMapping("/countProjectFollow")
    public Integer countProjectFollow(@RequestBody Long pid) {
        return (int)userProjectService.count(Wrappers.lambdaQuery(UserProject.class).eq(UserProject::getProjecteId, pid));
    }
    @PostMapping("/getFlowUser")
    public FlowUser getFlowUser(@RequestBody Long userId) {
        return userService.getFlowUser(userId);
    }
    @PostMapping("/listFlowUser")
    public List<FlowUser> listFlowUser(@RequestBody HashSet<Long> userIds) {
        return userService.listFlowUser(userIds);
    }
    @GetMapping("/countUserEvent")
    public Integer countUserEvent(@RequestParam Long targetId,@RequestParam Long userId) {
        return (int)userEventService.count(Wrappers.lambdaQuery(UserEvent.class).eq(UserEvent::getEventId, targetId).eq(UserEvent::getUserId, userId));
    }
    @GetMapping("/countUserProject")
    public Integer countUserProject(@RequestParam Long targetId,@RequestParam Long userId) {
        return (int)userProjectService.count(Wrappers.lambdaQuery(UserProject.class).eq(UserProject::getProjecteId, targetId).eq(UserProject::getUserId, userId));
    }
    @GetMapping("/countUserFollow")
    public Integer countUserFollow(@RequestParam Long targetId,@RequestParam Long userId) {
        return (int)userFollowService.count(Wrappers.lambdaQuery(UserFollow.class).eq(UserFollow::getFriendUid, targetId).eq(UserFollow::getFollowUid, userId));
    }

    @PostMapping("/saveUserEvent")
    public Boolean saveUserEvent(@RequestBody UserEvent userEvent) {
        return userEventService.save(userEvent);
    }

    @PostMapping("/saveUserProject")
    public Boolean saveUserProject(@RequestBody UserProject userProject) {
        return userProjectService.save(userProject);
    }

    @PostMapping("/saveUserFollow")
    public Boolean saveUserFollow(@RequestBody UserFollow userFollow) {
        return userFollowService.save(userFollow);
    }

    @PostMapping("/removeUserEvent")
    public Boolean removeUserEvent(@RequestBody UserEvent userEvent) {
        return userEventService.remove(Wrappers.lambdaQuery(UserEvent.class).eq(UserEvent::getUserId, userEvent.getUserId()).eq(UserEvent::getEventId, userEvent.getEventId()));
    }
    @PostMapping("/removeUserProject")
    public Boolean removeUserProject(@RequestBody UserProject userProject) {
        return userProjectService.remove(Wrappers.lambdaQuery(UserProject.class).eq(UserProject::getUserId, userProject.getUserId()).eq(UserProject::getProjecteId, userProject.getProjecteId()));
    }

    @PostMapping("/removeUserFollow")
    public Boolean removeUserFollow(@RequestBody UserFollow userFollow) {
        return userFollowService.remove(Wrappers.lambdaQuery(UserFollow.class).eq(UserFollow::getFollowUid, userFollow.getFollowUid()).eq(UserFollow::getFriendUid, userFollow.getFriendUid()));
    }


}
