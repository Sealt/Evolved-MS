package com.benin.evolved.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.benin.evolved.common.BaseResponse;
import com.benin.evolved.common.ErrorCode;
import com.benin.evolved.common.PageResponse;
import com.benin.evolved.common.ResultUtils;
import com.benin.evolved.exception.BusinessException;
import com.benin.evolved.model.dto.PostItem;
import com.benin.evolved.model.entity.File;
import com.benin.evolved.model.entity.Info;
import com.benin.evolved.model.entity.UserEvent;
import com.benin.evolved.model.entity.UserProject;
import com.benin.evolved.model.vo.flow.InfoVO;
import com.benin.evolved.model.vo.flow.ResVO;
import com.benin.evolved.recommend.UserBasedRecommender;
import com.benin.evolved.service.*;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.mahout.cf.taste.common.TasteException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author Benin
 * @Description
 * @Since 2024/3/26 19:32
 */
@RestController
@RequestMapping("/api/flow")
public class FlowController {
    @Resource
    IInfoService infoService;
    @Resource
    IFileService fileService;
    @Resource
    IResourceService resourceService;
    @Resource
    IEventService eventService;
    @Resource
    INodeService nodeService;
    @Resource
    IProjectService projectService;
    @Resource
    IUserService userService;
    @Resource
    IUserEventService userEventService;
    @Resource
    IUserProjectService userProjectService;

    @GetMapping("/getFollow")
    BaseResponse getFollow(@RequestParam Integer current, @RequestParam Integer size, HttpServletRequest httpServletRequest) {
        var opUser = userService.getLoginUser(httpServletRequest).getId();
        var userEvents = userEventService.list(Wrappers.lambdaQuery(UserEvent.class).eq(UserEvent::getUserId, opUser));
        var userProjects = userProjectService.list(Wrappers.lambdaQuery(UserProject.class).eq(UserProject::getUserId, opUser));
        // 获得事件ID对应的信息
        var eventIds = userEvents.stream().map(UserEvent::getEventId).collect(Collectors.toSet());
        var projectIds = userProjects.stream().map(UserProject::getProjecteId).collect(Collectors.toSet());
        IPage<InfoVO> infoVOS = null;
        IPage<ResVO> resVOS = null;
        if (!eventIds.isEmpty()) {
            infoVOS = infoService.getInfoFlow(new Page<Info>(1, -1), Wrappers.lambdaQuery(Info.class).in(Info::getEventId, eventIds), opUser);
        }
        if (!projectIds.isEmpty()) {
            resVOS = resourceService.listResourceVO(new Page<com.benin.evolved.model.entity.Resource>(1, -1), Wrappers.lambdaQuery(com.benin.evolved.model.entity.Resource.class).in(com.benin.evolved.model.entity.Resource::getProjectId, projectIds), opUser);
        }
        if (infoVOS == null && resVOS == null)
            return ResultUtils.success(null);
        List<PostItem> postItems = new ArrayList<>();
        if (!infoVOS.getRecords().isEmpty()) {
            for (var infoVO : infoVOS.getRecords()) {
                PostItem postItem = new PostItem();
                postItem.setInfo(infoVO);
                postItem.setTargetId(infoVO.getId());
                postItem.setPublishTime(infoVO.getPublishTime());
                postItem.setTyped(infoVO.getTyped());
                postItems.add(postItem);
            }
        }
        // 生成PostItems
        if (!resVOS.getRecords().isEmpty()) {
            for (var resVO : resVOS.getRecords()) {
                PostItem postItem = new PostItem();
                postItem.setRes(resVO);
                postItem.setTargetId(resVO.getId());
                postItem.setPublishTime(resVO.getPublishTime());
                postItem.setTyped(5);
                postItems.add(postItem);
            }
        }
        // 按照时间倒序
        postItems.sort(Comparator.comparing(PostItem::getPublishTime).reversed());
        // 构建分页对象
        PageResponse pageResponse = new PageResponse();
        pageResponse.setCurrent(current);
        pageResponse.setPageSize((postItems.size() + size - 1) / size);
        pageResponse.setTotal(postItems.size());
        var start = (current - 1) * size;
        var end = Math.min(start + size, postItems.size());
        pageResponse.setData(postItems.subList(start, end));
        return ResultUtils.success(pageResponse);
    }

    @GetMapping("/getHeadLines")
    BaseResponse getHeadLines(HttpServletRequest httpServletRequest) throws IOException, TasteException {
        var infoIds = UserBasedRecommender.getRecommendResults(userService.getLoginUser(httpServletRequest).getId(), 10);
        if (!infoIds.isEmpty()) {
            var infoVOS = infoService.getInfoFlow(new Page<Info>(1, 10), Wrappers.lambdaQuery(Info.class).in(Info::getId, infoIds), userService.getLoginUser(httpServletRequest).getId());
            if (infoVOS.getTotal() < 10)
            {
                var newInfoVOS = infoService.getInfoFlow(new Page<Info>(1, 10 - infoVOS.getTotal()), Wrappers.lambdaQuery(Info.class).last("order by rand()"), userService.getLoginUser(httpServletRequest).getId());
                newInfoVOS.getRecords().addAll(infoVOS.getRecords());
                return ResultUtils.success(newInfoVOS);
            }
            return ResultUtils.success(infoVOS);
        } else {
            var infoVOS = infoService.getInfoFlow(new Page<Info>(1, 10), Wrappers.lambdaQuery(Info.class).last("order by rand()"), userService.getLoginUser(httpServletRequest).getId());
            return ResultUtils.success(infoVOS);
        }
    }

    @GetMapping("/getInfos")
    BaseResponse getInfos(@RequestParam int size, @RequestParam int current, HttpServletRequest httpServletRequest) {
        var infoVOS = infoService.getInfoFlow(new Page<Info>(current, size), Wrappers.lambdaQuery(Info.class).eq(Info::getTyped, 0).orderByDesc(Info::getPublishTime), userService.getLoginUser(httpServletRequest).getId());
        return ResultUtils.success(infoVOS);
    }

    @GetMapping("/getExps")
    BaseResponse getExps(@RequestParam int size, @RequestParam int current, HttpServletRequest httpServletRequest) {
        var expVOS = infoService.getInfoFlow(new Page<Info>(current, size), Wrappers.lambdaQuery(Info.class).eq(Info::getTyped, 1).orderByDesc(Info::getPublishTime), userService.getLoginUser(httpServletRequest).getId());
        return ResultUtils.success(expVOS);
    }

    @GetMapping("/getRes")
    BaseResponse getRes(@RequestParam int size, @RequestParam int current, @RequestParam String type, HttpServletRequest httpServletRequest) {
        // type database
        if (type.equals("database")) {
            // 从File表列出所有有subId（加入资源库）的ResId集合
            var fileList = fileService.list(Wrappers.lambdaQuery(File.class).ne(File::getSubId, 0));
            if (fileList.isEmpty())
                return ResultUtils.success(null);
            Set<Long> resIds = fileList.stream().map(File::getResId).collect(Collectors.toSet());
            // 从Resource表根据Id集合列出数据，分页
            var resourceVOList = resourceService.listResourceVO(new Page<com.benin.evolved.model.entity.Resource>(current, size), Wrappers.lambdaQuery(com.benin.evolved.model.entity.Resource.class).in(com.benin.evolved.model.entity.Resource::getId, resIds), userService.getLoginUser(httpServletRequest).getId());
            return ResultUtils.success(resourceVOList);
        }
        // type all
        if (type.equals("all")) {
            // 默认按照发布时间倒序
            var resourceVOList = resourceService.listResourceVO(new Page<com.benin.evolved.model.entity.Resource>(current, size), Wrappers.lambdaQuery(com.benin.evolved.model.entity.Resource.class).orderByDesc(com.benin.evolved.model.entity.Resource::getPublishTime), userService.getLoginUser(httpServletRequest).getId());
            return ResultUtils.success(resourceVOList);
        }
        throw new BusinessException(ErrorCode.PARAMS_ERROR);
    }

    @GetMapping("/getByEvent")
    BaseResponse getByEvent(@RequestParam int size, @RequestParam int current, @RequestParam String type, @RequestParam Long eventId, HttpServletRequest httpServletRequest) {
        if (type.equals("info")) {
            var data = infoService.getInfoFlow(new Page<Info>(current, size), Wrappers.lambdaQuery(Info.class).eq(Info::getTyped, 0).eq(Info::getEventId, eventId).orderByDesc(Info::getPublishTime), userService.getLoginUser(httpServletRequest).getId());
            return ResultUtils.success(data);
        }
        if (type.equals("exp")) {
            var data = infoService.getInfoFlow(new Page<Info>(current, size), Wrappers.lambdaQuery(Info.class).eq(Info::getTyped, 1).eq(Info::getEventId, eventId).orderByDesc(Info::getPublishTime), userService.getLoginUser(httpServletRequest).getId());
            return ResultUtils.success(data);
        }
        if (type.equals("res")) {
            var data = resourceService.listResourceVO(new Page<com.benin.evolved.model.entity.Resource>(current, size), Wrappers.lambdaQuery(com.benin.evolved.model.entity.Resource.class).eq(com.benin.evolved.model.entity.Resource::getEventId, eventId).orderByDesc(com.benin.evolved.model.entity.Resource::getPublishTime), userService.getLoginUser(httpServletRequest).getId());
            return ResultUtils.success(data);
        }

        throw new BusinessException(ErrorCode.PARAMS_ERROR);
    }

    @GetMapping("/getByProject")
    BaseResponse getByProject(@RequestParam int size, @RequestParam int current, @RequestParam String type, @RequestParam Long projectId, HttpServletRequest httpServletRequest) {
        if (type.equals("res")) {
            var data = resourceService.listResourceVO(new Page<com.benin.evolved.model.entity.Resource>(current, size), Wrappers.lambdaQuery(com.benin.evolved.model.entity.Resource.class).eq(com.benin.evolved.model.entity.Resource::getProjectId, projectId).orderByDesc(com.benin.evolved.model.entity.Resource::getPublishTime), userService.getLoginUser(httpServletRequest).getId());
            return ResultUtils.success(data);
        }

        throw new BusinessException(ErrorCode.PARAMS_ERROR);
    }

    @GetMapping("/getByUser")
    BaseResponse getByUser(@RequestParam int size, @RequestParam int current, @RequestParam String type, @RequestParam Long userId, HttpServletRequest httpServletRequest) {
        if (type.equals("info")) {
            var data = infoService.getInfoFlow(new Page<Info>(current, size), Wrappers.lambdaQuery(Info.class).eq(Info::getTyped, 0).eq(Info::getUserId, userId).orderByDesc(Info::getPublishTime), userService.getLoginUser(httpServletRequest).getId());
            return ResultUtils.success(data);
        }
        if (type.equals("exp")) {
            var data = infoService.getInfoFlow(new Page<Info>(current, size), Wrappers.lambdaQuery(Info.class).eq(Info::getTyped, 1).eq(Info::getUserId, userId).orderByDesc(Info::getPublishTime), userService.getLoginUser(httpServletRequest).getId());
            return ResultUtils.success(data);
        }
        if (type.equals("res")) {
            var data = resourceService.listResourceVO(new Page<com.benin.evolved.model.entity.Resource>(current, size), Wrappers.lambdaQuery(com.benin.evolved.model.entity.Resource.class).eq(com.benin.evolved.model.entity.Resource::getUserId, userId).orderByDesc(com.benin.evolved.model.entity.Resource::getPublishTime), userService.getLoginUser(httpServletRequest).getId());
            return ResultUtils.success(data);
        }

        throw new BusinessException(ErrorCode.PARAMS_ERROR);
    }
}
