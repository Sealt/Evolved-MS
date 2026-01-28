//package com.benin.evolved.post.controller;
//
//import com.baomidou.mybatisplus.core.toolkit.Wrappers;
//import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
//import com.benin.evolved.common.model.BaseResponse;
//import com.benin.evolved.common.model.PageResponse;
//import com.benin.evolved.common.utils.ResultUtils;
//import com.benin.evolved.common.utils.UserContext;
//import com.benin.evolved.post.esdao.InfoEsDao;
//import com.benin.evolved.post.esdao.NodeEsDao;
//import com.benin.evolved.post.esdao.ResEsDao;
//import com.benin.evolved.post.model.dto.es.InfoEsDTO;
//import com.benin.evolved.post.model.dto.es.NodeEsDTO;
//import com.benin.evolved.post.model.dto.es.ResEsDTO;
//import com.benin.evolved.post.model.entity.*;
//import com.benin.evolved.post.service.*;
//import jakarta.annotation.Resource;
//import jakarta.servlet.http.HttpServletRequest;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.Set;
//import java.util.stream.Collectors;
//
///**
// * @Author Benin
// * @Description
// * @Since 2024/3/26 19:32
// */
//@RestController
//@RequestMapping("/api/search")
//public class SearchController {
//    @Resource
//    private InfoEsDao infoEsDao;
//    @Resource
//    private ResEsDao resEsDao;
//    @Resource
//    private NodeEsDao nodeEsDao;
//    @Resource
//    private IInfoService infoService;
//    @Resource
//    private IResourceService resourceService;
//    @Resource
//    private INodeService nodeService;
//    @Resource
//    private IEventService eventService;
//    @Resource
//    private IProjectService projectService;
//    @Resource
//    private IProjectSubService projectSubService;
//    @Resource
//    private ISearchHistoryService searchHistoryService;
//
//    @GetMapping("/info")
//    BaseResponse searchInfo(@RequestParam String keyword, @RequestParam int current, @RequestParam int size, HttpServletRequest httpServletRequest){
//        Pageable pageable = PageRequest.of(current-1, size);
//        var data = infoEsDao.findByContentAndTypedIs(keyword,0,pageable);
//        Set<Long> longs = data.get().map(InfoEsDTO::getId).collect(Collectors.toSet());
//        if (longs.isEmpty())
//            return ResultUtils.success(Collections.emptyList());
//        var infoVOS = infoService.getInfoFlow(new Page<Info>(1,data.getTotalElements()),Wrappers.lambdaQuery(Info.class).in(Info::getId,longs), UserContext.getUserId());
//        PageResponse pageResponse = new PageResponse();
//        pageResponse.setTotal(data.getTotalElements());
//        pageResponse.setCurrent(current);
//        pageResponse.setPageSize(data.getTotalPages());
//        pageResponse.setData(infoVOS.getRecords());
//        return ResultUtils.success(pageResponse);
//    }
//    @GetMapping("/exp")
//    BaseResponse searchExp(@RequestParam String keyword,@RequestParam int current,@RequestParam int size, HttpServletRequest httpServletRequest){
//        Pageable pageable = PageRequest.of(current-1, size);
//        var data = infoEsDao.findByContentAndTypedIs(keyword,1,pageable);
//        Set<Long> longs = data.get().map(InfoEsDTO::getId).collect(Collectors.toSet());
//        if (longs.isEmpty())
//            return ResultUtils.success(Collections.emptyList());
//        var expVOS = infoService.getInfoFlow(new Page<Info>(1,data.getTotalElements()),Wrappers.lambdaQuery(Info.class).in(Info::getId,longs),UserContext.getUserId());
//        PageResponse pageResponse = new PageResponse();
//        pageResponse.setTotal(data.getTotalElements());
//        pageResponse.setCurrent(current);
//        pageResponse.setPageSize(data.getTotalPages());
//        pageResponse.setData(expVOS.getRecords());
//        return ResultUtils.success(pageResponse);
//    }
//    @GetMapping("/res")
//    BaseResponse searchRes(@RequestParam String keyword,@RequestParam int current,@RequestParam int size, HttpServletRequest httpServletRequest){
//        Pageable pageable = PageRequest.of(current-1, size);
//        var data = resEsDao.findByContent(keyword,pageable);
//        Set<Long> longs = data.get().map(ResEsDTO::getId).collect(Collectors.toSet());
//        if (longs.isEmpty())
//            return ResultUtils.success(Collections.emptyList());
//        var resVOS = resourceService.listResourceVO(new Page<EvolveResource>(1,data.getTotalElements()),Wrappers.lambdaQuery(EvolveResource.class).in(EvolveResource::getId,longs),UserContext.getUserId());
//        PageResponse pageResponse = new PageResponse();
//        pageResponse.setTotal(data.getTotalElements());
//        pageResponse.setCurrent(current);
//        pageResponse.setPageSize(data.getTotalPages());
//        pageResponse.setData(resVOS.getRecords());
//        return ResultUtils.success(pageResponse);
//    }
//    @GetMapping("/node")
//    BaseResponse searchNode(@RequestParam String keyword,@RequestParam int current,@RequestParam int size,HttpServletRequest httpServletRequest,@RequestParam(required = false) String from){
//        Pageable pageable = PageRequest.of(current-1, size);
//        var data = nodeEsDao.findByContentOrTitle(keyword,keyword,pageable);
//        Set<Long> longs = data.get().map(NodeEsDTO::getId).collect(Collectors.toSet());
//        if (longs.isEmpty())
//            return ResultUtils.success(Collections.emptyList());
//        var nodeVOS = nodeService.listNodeVO(new Page<Node>(1,data.getTotalElements()),Wrappers.lambdaQuery(Node.class).in(Node::getId,longs),UserContext.getUserId());
//        PageResponse pageResponse = new PageResponse();
//        pageResponse.setTotal(data.getTotalElements());
//        pageResponse.setCurrent(current);
//        pageResponse.setPageSize(data.getTotalPages());
//        pageResponse.setData(nodeVOS.getRecords());
//        return ResultUtils.success(pageResponse);
//    }
//
//    @GetMapping("/user")
//    BaseResponse searchUser(@RequestParam String keyword,@RequestParam int current,@RequestParam int size,HttpServletRequest httpServletRequest){
////        var data = userService.searchByName(new Page<User>(current,size), keyword); TODO
//        return ResultUtils.success(null);
//    }
//
//    @GetMapping("/history")
//    BaseResponse getHistory(HttpServletRequest httpServletRequest){
//        var userId = UserContext.getUserId();
//        var data = searchHistoryService.list(Wrappers.lambdaQuery(SearchHistory.class).eq(SearchHistory::getUserId,userId).orderByDesc(SearchHistory::getCreateTime).last("limit 10"));
//        var returnArray = new ArrayList<String>();
//        for (SearchHistory history : data) {
//            returnArray.add(history.getContent());
//        }
//        return ResultUtils.success(returnArray);
//    }
//    @GetMapping("/getProjectSubs")
//    BaseResponse getProjectSubs(@RequestParam String query){
//        var data = projectSubService.list(Wrappers.lambdaQuery(ProjectSub.class).like(ProjectSub::getSubName,query));
//        data.forEach(projectSub -> {
//            projectSub.setProjectName(projectService.getById(projectSub.getProjectId()).getProjectName());
//        });
//        return ResultUtils.success(data);
//    }
//}
