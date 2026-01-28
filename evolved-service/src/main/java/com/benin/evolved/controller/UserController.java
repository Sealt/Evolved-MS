package com.benin.evolved.controller;

import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.benin.evolved.common.BaseResponse;
import com.benin.evolved.common.ErrorCode;
import com.benin.evolved.common.PageResponse;
import com.benin.evolved.common.ResultUtils;
import com.benin.evolved.constant.FileConstant;
import com.benin.evolved.exception.BusinessException;
import com.benin.evolved.mapper.InfoMapper;
import com.benin.evolved.model.dto.JwtUser;
import com.benin.evolved.model.dto.flow.FlowEvent;
import com.benin.evolved.model.dto.flow.FlowProject;
import com.benin.evolved.model.dto.user.RealAuth;
import com.benin.evolved.model.dto.user.UserLoginRequest;
import com.benin.evolved.model.dto.user.UserRequest;
import com.benin.evolved.model.entity.*;
import com.benin.evolved.model.vo.flow.InfoVO;
import com.benin.evolved.model.vo.flow.NodeVO;
import com.benin.evolved.model.vo.flow.ResVO;
import com.benin.evolved.model.vo.user.LoginUserVO;
import com.benin.evolved.model.vo.user.UserInfoVO;
import com.benin.evolved.service.*;
import com.benin.evolved.utils.JwtUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.protocol.HTTP;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.management.Query;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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
    private IImageService imageService;
    @Resource
    private IUserFollowService userFollowService;
    @Resource
    private IStarService starService;
    @Resource
    private IInfoService infoService;
    @Resource
    private IResourceService resourceService;
    @Resource
    private INodeService nodeService;
    @Resource
    private IUserEventService userEventService;
    @Resource
    private IEventService eventService;
    @Resource
    private IProjectService projectService;
    @Resource
    private IUserProjectService userProjectService;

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
        userService.joinUniversity(userService.getLoginUser(request).getId(), uniId);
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

    @GetMapping("/getLoginUser")
    public BaseResponse<JwtUser> getLoginUser(HttpServletRequest request) {
        return ResultUtils.success(userService.getLoginUser(request));
    }

    @PostMapping("/getUserInfo")
    public BaseResponse<UserInfoVO> getUserInfo(@RequestBody UserRequest userRequest, HttpServletRequest httpServletRequest) {
        var requestUserId = userService.getLoginUser(httpServletRequest).getId();
        var user = userService.getUserInfo(userRequest.getId(), userRequest.getInfoType(), requestUserId);

        return ResultUtils.success(user);
    }

    @PostMapping("/editUserName")
    public BaseResponse editUserName(@RequestBody UserRequest userRequest, HttpServletRequest request) {
        userService.editUserName(userService.getLoginUser(request).getId(), userRequest.getUserName());
        return ResultUtils.success(null);
    }

    @PostMapping("/editGender")
    public BaseResponse editGender(@RequestBody UserRequest userRequest, HttpServletRequest request) {
        userService.editUserGender(userService.getLoginUser(request).getId(), userRequest.getGender());
        return ResultUtils.success(null);
    }

    @PostMapping("/editBio")
    public BaseResponse editBio(@RequestBody UserRequest userRequest, HttpServletRequest request) {
        userService.editUserBio(userService.getLoginUser(request).getId(), userRequest.getBio());
        return ResultUtils.success(null);
    }

    @PostMapping("/editPassword")
    public BaseResponse editPassword(@RequestBody UserRequest userRequest, HttpServletRequest request) {
        if (!JwtUtils.checkToken(userRequest.getCheckToken()))
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        userService.editUserPassword(userService.getLoginUser(request).getId(), userRequest.getUserPassword());
        // todo redis token黑名单
        return ResultUtils.success(null);
    }

    @PostMapping("/submitAuth")
    public BaseResponse submitAuth(@RequestParam("file") MultipartFile file, @RequestParam("info") String authInfo, HttpServletRequest request) {
        // 调用图片上传服务得到成功地址
        Long opUserId = userService.getLoginUser(request).getId();
        String imageUrl = imageService.uploadImage(file, opUserId, FileConstant.IMAGE_AUTHFILE);
        // 处理认证数据
        var userAuth = JSONUtil.toBean(authInfo, RealAuth.class);
        userAuth.setFileUrl(imageUrl);
        userService.submitAuth(userAuth, request);
        return ResultUtils.success(null);
    }

    @PostMapping("/uploadAvatar")
    public BaseResponse uploadAvatar(@RequestParam("avatar") MultipartFile file, HttpServletRequest request) {
        // 调用图片上传服务得到成功地址
        Long opUserId = userService.getLoginUser(request).getId();
        String imageUrl = imageService.uploadImage(file, opUserId, FileConstant.IMAGE_AVATAR);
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
        Long opUserId = userService.getLoginUser(request).getId();
        String imageUrl = imageService.uploadImage(file, opUserId, FileConstant.IMAGE_BGIMG);
        // 写入User数据库
        var user = new User();
        user.setId(opUserId);
        user.setBgImg(imageUrl);
        userService.updateById(user);
        return ResultUtils.success(FileConstant.getFileHost() + imageUrl);
    }

    @GetMapping("/getFollow")
    public BaseResponse getFollow(@RequestParam("size") int size, @RequestParam("current") int current, HttpServletRequest request) {
        var follow = userFollowService.getFollowList(size, current, userService.getLoginUser(request).getId());
        return ResultUtils.success(follow);
    }

    @GetMapping("/getFans")
    public BaseResponse getFans(@RequestParam("size") int size, @RequestParam("current") int current, HttpServletRequest request) {
        var fans = userFollowService.getFansList(size, current, userService.getLoginUser(request).getId());
        return ResultUtils.success(fans);
    }

    @GetMapping("/getStars")
    public BaseResponse getStars(@RequestParam("size") int size, @RequestParam("current") int current, @RequestParam int typed, HttpServletRequest request) {
        var starLists = starService.page(new Page<>(current, size), Wrappers.lambdaQuery(Star.class).eq(Star::getUserId, userService.getLoginUser(request).getId()).eq(Star::getTyped, typed).orderByDesc(Star::getCreateTime));
        Set<Long> targetIds = starLists.getRecords().stream().map(Star::getTargetId).collect(Collectors.toSet());
        if (targetIds.isEmpty()) {
            return ResultUtils.success(new ArrayList<>());
        }
        PageResponse pageResponse = new PageResponse();
        pageResponse.setPageSize(starLists.getPages());
        pageResponse.setCurrent(starLists.getCurrent());
        pageResponse.setTotal(starLists.getTotal());
        if (typed == 0 || typed == 1) {
            IPage<InfoVO> results = infoService.getInfoFlow(new Page<>(0, -1), Wrappers.lambdaQuery(Info.class).in(Info::getId, targetIds), userService.getLoginUser(request).getId());
            pageResponse.setData(results.getRecords());
            return ResultUtils.success(pageResponse);
        } else if (typed == 5) {
            IPage<ResVO> results = resourceService.listResourceVO(new Page<>(0, -1), Wrappers.lambdaQuery(com.benin.evolved.model.entity.Resource.class).in(com.benin.evolved.model.entity.Resource::getId, targetIds), userService.getLoginUser(request).getId());
            pageResponse.setData(results.getRecords());
            return ResultUtils.success(pageResponse);
        } else if (typed == 3) {
            IPage<NodeVO> results = nodeService.listNodeVO(new Page<>(0, -1), Wrappers.lambdaQuery(Node.class).in(Node::getId, targetIds), userService.getLoginUser(request).getId());
            pageResponse.setData(results.getRecords());
            return ResultUtils.success(pageResponse);
        } else {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
    }

    @GetMapping("/getUserEvent")
    public BaseResponse getUserEvent(HttpServletRequest request) {
        List<UserEvent> lists = userEventService.list(Wrappers.lambdaQuery(UserEvent.class).eq(UserEvent::getUserId, userService.getLoginUser(request).getId()).orderByDesc(UserEvent::getCreateTime));
        Set<Long> longs = lists.stream().map(UserEvent::getEventId).collect(Collectors.toSet());
        if (longs.isEmpty()) {
            return ResultUtils.success(new ArrayList<>());
        }
        List<Event> events = eventService.list(Wrappers.lambdaQuery(Event.class).in(Event::getId, longs).orderByDesc(Event::getCreateTime));
        return ResultUtils.success(events);
    }

    @GetMapping("/getUserProject")
    public BaseResponse getUserProject(HttpServletRequest request) {
        List<UserProject> lists = userProjectService.list(Wrappers.lambdaQuery(UserProject.class).eq(UserProject::getUserId, userService.getLoginUser(request).getId()).orderByDesc(UserProject::getCreateTime));
        Set<Long> longs = lists.stream().map(UserProject::getProjecteId).collect(Collectors.toSet());
        if (longs.isEmpty()) {
            return ResultUtils.success(new ArrayList<>());
        }
        List<Project> projects = projectService.list(Wrappers.lambdaQuery(Project.class).in(Project::getId, longs).orderByDesc(Project::getCreateTime));
        return ResultUtils.success(projects);
    }
}
