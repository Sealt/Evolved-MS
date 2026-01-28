package com.benin.evolved.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.benin.evolved.common.ErrorCode;
import com.benin.evolved.common.ResultUtils;
import com.benin.evolved.exception.BusinessException;
import com.benin.evolved.model.dto.flow.FlowEvent;
import com.benin.evolved.model.dto.flow.FlowProject;
import com.benin.evolved.model.dto.flow.FlowUser;
import com.benin.evolved.model.entity.*;
import com.benin.evolved.mapper.ResourceMapper;
import com.benin.evolved.model.vo.flow.InfoVO;
import com.benin.evolved.model.vo.flow.ResVO;
import com.benin.evolved.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.benin.evolved.utils.NetUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
@Service
public class ResourceServiceImpl extends ServiceImpl<ResourceMapper, Resource> implements IResourceService {

    @jakarta.annotation.Resource
    IFileService fileService;
    @jakarta.annotation.Resource
    IUserService userService;
    @jakarta.annotation.Resource
    IProjectService projectService;
    @jakarta.annotation.Resource
    ILikedService likedService;
    @jakarta.annotation.Resource
    IStarService starService;
    @jakarta.annotation.Resource
    IEventService eventService;

    @Override
    public IPage<ResVO> listResourceVO(Page<Resource> page, LambdaQueryWrapper<Resource> queryWrapper, Long requestUserId) {
        var resourceList = page(page, queryWrapper);
        if (resourceList.getTotal() == 0 && resourceList.getRecords().isEmpty())
            return new Page<>(0, -1);
        // 拿出数据部分单独处理
        var originRecord = resourceList.getRecords();
        // 为每一项Resource记录id和需要写入的FileList
        Map<Long, ArrayList<File>> fileMap = new HashMap<>();
        for (Resource resource : originRecord) {
            var scope = JSONUtil.toList(resource.getFileList(), Long.class);
            var files = fileService.list(Wrappers.lambdaQuery(File.class).in(File::getId, scope));
            fileMap.put(resource.getId(), (ArrayList<File>) files);
        }
        // 把总数据转换为 VO 数据
        var resourceVOList = resourceList.convert(com.benin.evolved.model.entity.Resource::convertVO);
        var VORecords = resourceVOList.getRecords();
        // 向VO中插入对应的FileList数据
        VORecords.forEach(e -> e.setFileList(fileMap.get(e.getId())));
        // 取出userId置换用户数据
        Set<Long> userIds = VORecords.stream().map(ResVO::getUserId).collect(Collectors.toSet());
        List<FlowUser> userInfos = userService.listFlowUser(userIds);
        Map<Long, FlowUser> userMap = userInfos.stream().collect(Collectors.toMap(FlowUser::getId, flowUser -> flowUser));
        VORecords.forEach(e -> e.setUser(userMap.get(e.getUserId())));
        // 取出projectId置换事件数据
        Set<Long> projectIds = VORecords.stream().map(ResVO::getProjectId).collect(Collectors.toSet());
        List<FlowProject> projectInfos = projectService.listFlowProject(projectIds);
        Map<Long, FlowProject> projectMap = projectInfos.stream().collect(Collectors.toMap(FlowProject::getId, flowProject -> flowProject));
        VORecords.forEach(e -> e.setProject(projectMap.get(e.getProjectId())));
        // 取出eventId置换事件数据
        Set<Long> eventIds = VORecords.stream().map(ResVO::getEventId).collect(Collectors.toSet());
        List<FlowEvent> eventInfos = eventService.listFlowEvent(eventIds);
        Map<Long, FlowEvent> eventMap = eventInfos.stream().collect(Collectors.toMap(FlowEvent::getId, flowEvent -> flowEvent));
        VORecords.forEach(e -> e.setEvent(eventMap.get(e.getEventId())));
        // isLike
        Set<Long> resIds = VORecords.stream().map(ResVO::getId).collect(Collectors.toSet());
        List<Liked> likeInfos = likedService.list(Wrappers.lambdaQuery(Liked.class).eq(Liked::getUserId, requestUserId).in(Liked::getTargetId, resIds));
        Map<Long, Boolean> likedMap = likeInfos.stream().collect(Collectors.toMap(Liked::getTargetId, e -> true));
        VORecords.forEach(e -> e.setIsLike(likedMap.get(e.getId())));
        // isStar
        List<Star> starInfos = starService.list(Wrappers.lambdaQuery(Star.class).eq(Star::getUserId, requestUserId).in(Star::getTargetId, resIds));
        Map<Long, Boolean> starMap = starInfos.stream().collect(Collectors.toMap(Star::getTargetId, e -> true));
        VORecords.forEach(e -> e.setIsStar(starMap.get(e.getId())));
        // IP置换归属地
        VORecords.forEach(e -> {
            e.setPublishIp(NetUtils.getIPText(NetUtils.searchIP(e.getPublishIp())));
        });
        resourceVOList.setRecords(VORecords);
        return resourceVOList;
    }

    @Override
    public ResVO getResVO(Long resId, Long requestUserId) {
        var data = this.getById(resId);
        var scope = JSONUtil.toList(data.getFileList(), Long.class);
        // 获取fileList数组并读取所有File数据写入到VO
        var files = fileService.list(Wrappers.lambdaQuery(File.class).in(File::getId, scope));
        var result = data.convertVO();
        result.setFileList((ArrayList<File>) files);
        // 取userId读取user写入
        result.setUser(userService.getFlowUser(result.getUserId()));
        // 取projectId读取project写入
        result.setProject(projectService.getFlowProject(result.getProjectId()));
        // 取eventId读取event写入
        result.setEvent(eventService.getFlowEvent(result.getEventId()));
        // isLike
        result.setIsLike(likedService.count(Wrappers.lambdaQuery(Liked.class).eq(Liked::getUserId, requestUserId).eq(Liked::getTargetId, result.getId())) == 1 ? true : null);
        // isStar
        result.setIsStar(starService.count(Wrappers.lambdaQuery(Star.class).eq(Star::getUserId, requestUserId).eq(Star::getTargetId, result.getId())) == 1 ? true : null);
        // IP置换归属地
        result.setPublishIp(NetUtils.getIPText(NetUtils.searchIP(result.getPublishIp())));
        return result;
    }

    @Override
    public Boolean checkExist(Long targetId) {
        long count = this.count(Wrappers.lambdaQuery(Resource.class).eq(Resource::getId, targetId));
        return count != 0;
    }
}
