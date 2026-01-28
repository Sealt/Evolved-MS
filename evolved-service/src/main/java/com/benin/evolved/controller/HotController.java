package com.benin.evolved.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.benin.evolved.common.BaseResponse;
import com.benin.evolved.common.ErrorCode;
import com.benin.evolved.common.ResultUtils;
import com.benin.evolved.exception.BusinessException;
import com.benin.evolved.model.entity.HotPoint;
import com.benin.evolved.model.entity.HotPost;
import com.benin.evolved.service.*;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.weaver.Dump;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @Author Benin
 * @Description
 * @Since 2024/3/26 19:32
 */
@RestController
@RequestMapping("/api/hot")
public class HotController {
    @Resource
    private ISearchHistoryService searchHistoryService;
    @Resource
    private IUserService userService;
    @Resource
    private IInfoService infoService;
    @Resource
    private IResourceService resourceService;
    @Resource
    private IEventService eventService;
    @Resource
    private INodeService nodeService;
    @Resource
    private IProjectService projectService;
    @Resource
    private IFileService fileService;
    @Resource
    private IHotPostService hotPostService;
    @Resource
    private IHotPointService hotPointService;
    @GetMapping("/getHotList")
    BaseResponse getHotList(@RequestParam Integer typed, HttpServletRequest httpServletRequest){
        // type 0 = all
        if (typed == 0){
            var data = hotPointService.list(Wrappers.lambdaQuery(HotPoint.class).orderByDesc(HotPoint::getBatchTime).orderByDesc(HotPoint::getSort).last("limit 10"));
            var opUserId = userService.getLoginUser(httpServletRequest).getId();
            for (HotPoint point : data) { // 3 8 2 4
                if (point.getTyped() == 2 ){
                    point.setTitle(eventService.getFlowEvent(point.getTargetId()).getEventName());
                }
                if (point.getTyped() == 3 ){
                    point.setTitle(nodeService.getNodeVO(point.getTargetId(),opUserId).getTitle());
                }
                if (point.getTyped() == 4 ){
                    point.setTitle(projectService.getFlowProject(point.getTargetId()).getProjectName());
                }
                if (point.getTyped() == 8 ){
                    point.setTitle(fileService.getById(point.getTargetId()).getFileName());
                    point.setTargetId(fileService.getById(point.getTargetId()).getResId());
                }
            }
            return ResultUtils.success(data);
        }
        // type 1 = event
        if (typed == 1){
            // newest batchTime data
            var newest = hotPointService.getOne(Wrappers.lambdaQuery(HotPoint.class).orderByDesc(HotPoint::getBatchTime).last("limit 1")).getBatchTime();
            var data = hotPointService.list(Wrappers.lambdaQuery(HotPoint.class).eq(HotPoint::getTyped,2).eq(HotPoint::getBatchTime,newest).orderByDesc(HotPoint::getSort).last("limit 10"));
            var opUserId = userService.getLoginUser(httpServletRequest).getId();
            for (HotPoint point : data) {
                point.setTitle(eventService.getFlowEvent(point.getTargetId()).getEventName());
            }
            return ResultUtils.success(data);
        }
        // type 2 = node
        if (typed == 2){
            var newest = hotPointService.getOne(Wrappers.lambdaQuery(HotPoint.class).orderByDesc(HotPoint::getBatchTime).last("limit 1")).getBatchTime();
            var data = hotPointService.list(Wrappers.lambdaQuery(HotPoint.class).eq(HotPoint::getTyped,3).eq(HotPoint::getBatchTime,newest).orderByDesc(HotPoint::getSort).last("limit 10"));
            var opUserId = userService.getLoginUser(httpServletRequest).getId();
            for (HotPoint point : data) {
                point.setTitle(nodeService.getNodeVO(point.getTargetId(),opUserId).getTitle());
            }
            return ResultUtils.success(data);
        }
        // type 3 = project
        if (typed == 3){
            var newest = hotPointService.getOne(Wrappers.lambdaQuery(HotPoint.class).orderByDesc(HotPoint::getBatchTime).last("limit 1")).getBatchTime();
            var data = hotPointService.list(Wrappers.lambdaQuery(HotPoint.class).eq(HotPoint::getTyped,4).eq(HotPoint::getBatchTime,newest).orderByDesc(HotPoint::getSort).last("limit 10"));
            var opUserId = userService.getLoginUser(httpServletRequest).getId();
            for (HotPoint point : data) {
                point.setTitle(projectService.getFlowProject(point.getTargetId()).getProjectName());
            }
            return ResultUtils.success(data);
        }
        // type 4 = file
        if (typed == 4){
            var newest = hotPointService.getOne(Wrappers.lambdaQuery(HotPoint.class).orderByDesc(HotPoint::getBatchTime).last("limit 1")).getBatchTime();
            var data = hotPointService.list(Wrappers.lambdaQuery(HotPoint.class).eq(HotPoint::getTyped,8).eq(HotPoint::getBatchTime,newest).orderByDesc(HotPoint::getSort).last("limit 10"));
            var opUserId = userService.getLoginUser(httpServletRequest).getId();
            for (HotPoint point : data) {
                point.setTitle(fileService.getById(point.getTargetId()).getFileName());
                point.setTargetId(fileService.getById(point.getTargetId()).getResId());
            }
            return ResultUtils.success(data);
        }
        throw new BusinessException(ErrorCode.PARAMS_ERROR);
    }
    @GetMapping("/getHotSearch")
    BaseResponse getHotSearch(){
        var data = searchHistoryService.getHotSearchHistory();
        return ResultUtils.success(data);
    }
    @GetMapping("/getHotFlow")
    BaseResponse getHotFlow(HttpServletRequest httpServletRequest){
        var opUserId = userService.getLoginUser(httpServletRequest).getId();
        var data = hotPostService.list(Wrappers.lambdaQuery(HotPost.class).orderByDesc(HotPost::getBatchTime).orderByDesc(HotPost::getSort).last("limit 10"));
        List list = new ArrayList<>();
        for (HotPost post : data) {
            if (post.getTyped() == 0 || post.getTyped() == 1){
                list.add(infoService.getInfoVO(post.getTargetId(),opUserId));
            }
            if (post.getTyped() == 5){
                list.add(resourceService.getResVO(post.getTargetId(),opUserId));
            }
        }
        return ResultUtils.success(list);
    }
    @GetMapping("/getHotEvents")
    BaseResponse getHotEvents(){
        return ResultUtils.success(null);
    }
}
