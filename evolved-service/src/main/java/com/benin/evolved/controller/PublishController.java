package com.benin.evolved.controller;

import cn.hutool.json.JSONUtil;
import co.elastic.clients.elasticsearch.nodes.Http;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.benin.evolved.annotation.AuthCheck;
import com.benin.evolved.common.BaseResponse;
import com.benin.evolved.common.ErrorCode;
import com.benin.evolved.common.ResultUtils;
import com.benin.evolved.model.dto.action.NodeTargetIds;
import com.benin.evolved.model.entity.*;
import com.benin.evolved.model.vo.publish.EventItemVO;
import com.benin.evolved.model.vo.publish.FileItemVO;
import com.benin.evolved.model.vo.publish.ProjectItemVO;
import com.benin.evolved.service.*;
import com.benin.evolved.utils.NetUtils;
import jakarta.annotation.Resource;
import jakarta.json.Json;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.http.conn.ssl.PrivateKeyStrategy;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
@RestController
@RequestMapping("/api/publish")
public class PublishController {

    @Resource
    private IInfoService infoService;
    @Resource
    private IEventService eventService;
    @Resource
    private IResourceService resourceService;
    @Resource
    private IProjectService projectService;
    @Resource
    private INodeService nodeService;
    @Resource
    private IImageService imageService;
    @Resource
    private IFileService fileService;
    @Resource
    private IUserService userService;
    @Resource
    private IEventLargeService eventLargeService;
    @Resource
    private IProjectLargeService projectLargeService;
    @Resource
    private IUserEventService userEventService;
    @Resource
    private IUserProjectService userProjectService;
    @Resource
    private INotifyEventService notifyEventService; // 节点更新提醒 事件新增了infoexpres不提醒暂时
    @Resource
    private INotifyResourceService notifyResourceService; // 项目新增res 暂不提醒

    @PostMapping("/info")
    @AuthCheck(mustPermission = "publish")
    BaseResponse pubInfo(@RequestParam(value = "images", required = false) MultipartFile[] images, @RequestParam("data") String data, HttpServletRequest request) {
        // 获取用户
        var opUserId = userService.getLoginUser(request).getId();
        // 上传文件
        var imageList = new ArrayList<String>();
        if (images != null) {
            for (MultipartFile image : images) {
                imageList.add(imageService.uploadImage(image, opUserId, "info"));
            }
        }
        // 处理内容
        var info = JSONUtil.toBean(data, Info.class);
        // todo info贴文内容审查
        info.setInfoStatus(0); // 0 通过 1 审核 2 仅个人可见 3 不可见
        // 置入内容
        info.setPublishIp(NetUtils.getIpAddress(request));
        info.setImageList(imageList);
        // 写入数据库
        infoService.save(info);
        return ResultUtils.success(null);
    }

    @PostMapping("/resource")
    @AuthCheck(mustPermission = "publish")
    BaseResponse pubResource(@RequestParam(value = "images", required = false) MultipartFile[] images, @RequestParam(value = "files", required = false) MultipartFile[] files, @RequestParam("data") String resource,@RequestParam("fileInfo") String fileInfo, HttpServletRequest request) {
        // 获取用户
        var opUserId = userService.getLoginUser(request).getId();
        // 上传图片
        var imageList = new ArrayList<String>();
        if (images != null) {
            for (MultipartFile image : images) {
                imageList.add(imageService.uploadImage(image, opUserId, "resource"));
            }
        }
        // 上传文件
        var fileList = new ArrayList<String>();
        var fileItems = JSONUtil.toList(fileInfo,FileItemVO.class);
        if (fileInfo != null) {
            int i = 0;
            for (FileItemVO fileItemVO:fileItems) {
                fileList.add(fileService.uploadFile(files, opUserId, "file", fileItemVO).toString());
                i++;
            }
        }
        // 处理前端传入的资源对象
        var res = JSONUtil.toBean(resource, com.benin.evolved.model.entity.Resource.class);

        // 内容审查 todo 内容和资源文件名审查
        res.setResourceStatus(0);// 0 通过 1 审核 2 仅个人可见 3 不可见
        // fileList 字段写入数组：全部文件的Id
        res.setFileList(JSONUtil.toJsonStr(fileList));
        // 置入内容
        res.setPublishIp(NetUtils.getIpAddress(request));
        res.setImageList(imageList);
        res.setUserId(opUserId);
        res.setCommentStatus(0); // 允许评论
        // 写入数据库
        resourceService.save(res);
        // 写入File记录的resID
        UpdateWrapper<File> updateWrapper = new UpdateWrapper<>();
        updateWrapper.in("id",fileList).set("resId",res.getId());
        fileService.update(updateWrapper);
        return ResultUtils.success(null);
    }

    @PostMapping("/event")
    @AuthCheck(mustPermission = "manager")
    BaseResponse pubEvent(@RequestBody Event event) {
        event.setIcon("/res/event_default.jpg");
        event.setSort(0);
        eventService.save(event);
        return ResultUtils.success(null);
    }

    @PostMapping("/project")
    @AuthCheck(mustPermission = "manager")
    BaseResponse pubProject(@RequestBody Project project) {
        project.setIcon("/res/project_default.jpg");
        project.setSort(0);
        projectService.save(project);
        return ResultUtils.success(null);
    }

    @PostMapping("/node")
    @AuthCheck(mustPermission = "eventer")
    BaseResponse pubNode(@RequestBody Node node, HttpServletRequest request) {
        node.setPublishIp(NetUtils.getIpAddress(request));
        var nodeTargetIds = new NodeTargetIds();
        nodeTargetIds.setInfos(new ArrayList<NodeTargetIds.NodeTargetItem>());
        nodeTargetIds.setExps(new ArrayList<NodeTargetIds.NodeTargetItem>());
        nodeTargetIds.setResources(new ArrayList<NodeTargetIds.NodeTargetItem>());
        node.setTargetIds(nodeTargetIds);
        nodeService.save(node);
        userEventService.list(Wrappers.lambdaQuery(UserEvent.class).eq(UserEvent::getEventId,node.getEventId())).forEach(userEvent -> {
            var notifyEvent = new NotifyEvent();
            notifyEvent.setUserId(userEvent.getUserId());
            notifyEvent.setEventId(node.getEventId());
            notifyEvent.setNodeId(node.getId());
            notifyEvent.setIsRead(0);
            notifyEventService.save(notifyEvent);
        });
        return ResultUtils.success(null);
    }

    @GetMapping("/getTargetList")
    @AuthCheck(mustPermission = "publish")
    BaseResponse getTargetList(@RequestParam("typed") int type, @RequestParam("query") String query) {
        List<EventItemVO> eventData = null;
        List<ProjectItemVO> projectData = null;

        if (type == 1) { // 事件
            eventData = eventService.listItemVO(query);
            return ResultUtils.success(eventData);
        } else if (type == 2) { // 项目
            projectData = projectService.listItemVO(query);
            return ResultUtils.success(projectData);
        } else if (type == 3) { // 事件类目
            QueryWrapper<EventLarge> eventLargeWrapper = new QueryWrapper<>();
            eventLargeWrapper.like("largeName",query);
            var eventLargeData = eventLargeService.list(eventLargeWrapper);
            return ResultUtils.success(eventLargeData);
        }else if (type == 4) { // 项目大类
            QueryWrapper<ProjectLarge> projectLargeWrapper = new QueryWrapper<>();
            projectLargeWrapper.like("largeName",query);
            var projectLargeData = projectLargeService.list(projectLargeWrapper);
            return ResultUtils.success(projectLargeData);
        } else {
            return ResultUtils.error(ErrorCode.PARAMS_ERROR);
        }

    }
}
