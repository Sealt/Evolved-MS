package com.benin.evolved.controller;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.benin.evolved.common.BaseResponse;
import com.benin.evolved.common.ResultUtils;
import com.benin.evolved.model.entity.*;
import com.benin.evolved.service.*;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Author Benin
 * @Description
 * @Since 2024/3/26 19:32
 */
@RestController
@RequestMapping("/api/res")
public class ResController {
    @Resource
    IProjectLargeService projectLargeService;
    @Resource
    IProjectService projectService;
    @Resource
    IResourceService resourceService;
    @Resource
    IProjectSubService projectSubService;
    @Resource
    IFileService fileService;
    @Resource
    IUserService userService;
    @Resource
    IUserProjectService userProjectService;
    @GetMapping("/getStatCard")
    BaseResponse getStatCard(){
        return ResultUtils.success(null);
    }

    @GetMapping("/getSorts")
    BaseResponse getSorts(){
        var data = projectLargeService.list();
        return ResultUtils.success(data);
    }
    @GetMapping("/getProject")
    BaseResponse getProject(@RequestParam Long projectId,HttpServletRequest httpServletRequest){
        var data = projectService.getById(projectId);
        if (data != null) {
            data.setIsFollow(userProjectService.count(Wrappers.lambdaQuery(UserProject.class).eq(UserProject::getProjecteId, projectId).eq(UserProject::getUserId, userService.getLoginUser(httpServletRequest).getId())) != 0 ? true : null);
            data.setFollowCount((int) userProjectService.count(Wrappers.lambdaQuery(UserProject.class).eq(UserProject::getProjecteId, projectId)));
        }
        return ResultUtils.success(data);
    }
    @GetMapping("/getProjects")
    BaseResponse getProjects(@RequestParam int largeId,HttpServletRequest httpServletRequest){
        var data = projectService.list(Wrappers.lambdaQuery(Project.class).eq(Project::getLargeId,largeId).orderByDesc(Project::getSort));
        if (!data.isEmpty()){
            Set<Long> projectIds = data.stream().map(Project::getId).collect(Collectors.toSet());
            List<UserProject> userProjects = userProjectService.list(Wrappers.lambdaQuery(UserProject.class).in(UserProject::getProjecteId, projectIds).eq(UserProject::getUserId,userService.getLoginUser(httpServletRequest).getId()));
            Map<Long,Boolean> followMaps = userProjects.stream().collect(Collectors.toMap(UserProject::getProjecteId, e->true));
            data.forEach(e->{
                if (followMaps.get(e.getId()) != null)
                    e.setIsFollow(true);
            });
        }
        return ResultUtils.success(data);
    }
    @GetMapping("/getResource")
    BaseResponse getResource(@RequestParam Long resId, HttpServletRequest httpServletRequest){
        var data = resourceService.getResVO(resId,userService.getLoginUser(httpServletRequest).getId());
        return ResultUtils.success(data);
    }
    @GetMapping("/getFiles")
    BaseResponse getFiles(@RequestParam int subId){
        var data = fileService.list(Wrappers.lambdaQuery(File.class).eq(File::getSubId,subId));
        return ResultUtils.success(data);
    }
    @GetMapping("/getDatabase")
    BaseResponse getDatabase(@RequestParam Long projectId){
        var data = projectSubService.list(Wrappers.lambdaQuery(ProjectSub.class).eq(ProjectSub::getProjectId,projectId).orderByDesc(ProjectSub::getSort));
        return ResultUtils.success(data);
    }
}
