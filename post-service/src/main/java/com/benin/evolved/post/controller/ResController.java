package com.benin.evolved.post.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.benin.evolved.common.model.BaseResponse;
import com.benin.evolved.common.utils.ResultUtils;
import com.benin.evolved.common.utils.UserContext;
import com.benin.evolved.post.client.UserClient;
import com.benin.evolved.post.model.entity.*;
import com.benin.evolved.post.model.vo.flow.ResVO;
import com.benin.evolved.post.service.*;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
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
    UserClient userClient;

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
            data.setIsFollow(userClient.projectIsFollow(projectId) != 0 ? true : null);
            data.setFollowCount(userClient.countProjectFollow(projectId));
        }
        return ResultUtils.success(data);
    }

    @GetMapping("/getProjects")
    BaseResponse getProjects(@RequestParam int largeId,HttpServletRequest httpServletRequest){
        var data = projectService.list(Wrappers.lambdaQuery(Project.class).eq(Project::getLargeId,largeId).orderByDesc(Project::getSort));
        if (!data.isEmpty()){
            Set<Long> projectIds = data.stream().map(Project::getId).collect(Collectors.toSet());
            List<UserProject> userProjects = userClient.listUserProjectInSet(projectIds);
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
        var data = resourceService.getResVO(resId, UserContext.getUserId());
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

    // FEIGN

    @GetMapping("/checkResourceExist")
    Boolean checkExist(@RequestParam Long targetId){
        return resourceService.checkExist(targetId);
    }

    @PostMapping("/listProjects")
    List<Project> listProjects(@RequestBody HashSet<Long> ids){
        return projectService.list(Wrappers.lambdaQuery(Project.class).in(Project::getId, ids).orderByDesc(Project::getCreateTime));
    }

    @GetMapping("/getResFlow")
    Page<ResVO> getResFlow(@RequestParam HashSet<Long> targetIds, @RequestParam Long userId){
        return resourceService.listResourceVO(new Page<>(0, -1), Wrappers.lambdaQuery(EvolveResource.class).in(EvolveResource::getId, targetIds), userId);
    }

    @GetMapping("/getOneProject")
    Project getOneProject(@RequestParam Long projectId){
        return projectService.getById(projectId);
    }

    @GetMapping("/getOneFile")
    File getOneFile(@RequestParam Long fileId){
        return fileService.getById(fileId);
    }

    @GetMapping("/getOneResource")
    EvolveResource getOneResource(@RequestParam Long targetId) {
        return resourceService.getOne(Wrappers.lambdaQuery(EvolveResource.class).eq(EvolveResource::getId, targetId));
    }

    @GetMapping("/addResourceAction")
    Boolean addResourceAction(@RequestParam Long targetId,@RequestParam String action) {
        if (action.equals("like")){
            var likeCount = resourceService.getOne(Wrappers.lambdaQuery(EvolveResource.class).eq(EvolveResource::getId, targetId)).getLikeCount();
            return resourceService.update(Wrappers.lambdaUpdate(EvolveResource.class).eq(EvolveResource::getId, targetId).set(EvolveResource::getLikeCount, likeCount + 1));
        }
        if (action.equals("star")){
            var starCount = resourceService.getOne(Wrappers.lambdaQuery(EvolveResource.class).eq(EvolveResource::getId, targetId)).getStarCount();
            return resourceService.update(Wrappers.lambdaUpdate(EvolveResource.class).eq(EvolveResource::getId, targetId).set(EvolveResource::getStarCount, starCount + 1));
        }
        if (action.equals("comment")){
            var commentCount = resourceService.getOne(Wrappers.lambdaQuery(EvolveResource.class).eq(EvolveResource::getId, targetId)).getCommentCount();
            return resourceService.update(Wrappers.lambdaUpdate(EvolveResource.class).eq(EvolveResource::getId, targetId).set(EvolveResource::getCommentCount, commentCount + 1));
        }
        return false;
    }

    @GetMapping("/minusResourceAction")
    Boolean minusResourceAction(@RequestParam Long targetId,@RequestParam String action) {
        if (action.equals("like")){
            var likeCount = resourceService.getOne(Wrappers.lambdaQuery(EvolveResource.class).eq(EvolveResource::getId, targetId)).getLikeCount();
            return resourceService.update(Wrappers.lambdaUpdate(EvolveResource.class).eq(EvolveResource::getId, targetId).set(EvolveResource::getLikeCount, likeCount - 1));
        }
        if (action.equals("star")){
            var starCount = resourceService.getOne(Wrappers.lambdaQuery(EvolveResource.class).eq(EvolveResource::getId, targetId)).getStarCount();
            return resourceService.update(Wrappers.lambdaUpdate(EvolveResource.class).eq(EvolveResource::getId, targetId).set(EvolveResource::getStarCount, starCount - 1));
        }
        if (action.equals("comment")){
            var commentCount = resourceService.getOne(Wrappers.lambdaQuery(EvolveResource.class).eq(EvolveResource::getId, targetId)).getCommentCount();
            return resourceService.update(Wrappers.lambdaUpdate(EvolveResource.class).eq(EvolveResource::getId, targetId).set(EvolveResource::getCommentCount, commentCount - 1));
        }
        return false;
    }
}
