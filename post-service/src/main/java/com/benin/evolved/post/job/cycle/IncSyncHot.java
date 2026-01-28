//package com.benin.evolved.post.job.cycle; TODO 改造为给HOT提供数据
//
//import com.baomidou.mybatisplus.core.toolkit.Wrappers;
//import com.benin.evolved.mapper.FileMapper;
//import com.benin.evolved.mapper.InfoMapper;
//import com.benin.evolved.mapper.NodeMapper;
//import com.benin.evolved.mapper.ResourceMapper;
//import com.benin.evolved.model.dto.HotItem;
//import com.benin.evolved.model.entity.Event;
//import com.benin.evolved.model.entity.HotPoint;
//import com.benin.evolved.model.entity.HotPost;
//import com.benin.evolved.model.entity.Project;
//import com.benin.evolved.post.service.IEventService;
//import com.benin.evolved.post.service.IInfoService;
//import com.benin.evolved.post.service.IProjectService;
//import com.benin.evolved.post.service.IResourceService;
//import jakarta.annotation.Resource;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//
//@Component
//@Slf4j
//public class IncSyncHot {
//    @Resource
//    private InfoMapper infoMapper;
//    @Resource
//    private NodeMapper nodeMapper;
//    @Resource
//    private FileMapper fileMapper;
//    @Resource
//    private IInfoService infoService;
//    @Resource
//    private IEventService eventService;
//    @Resource
//    private IProjectService projectService;
//    @Resource
//    private ResourceMapper resourceMapper;
//    @Resource
//    private IResourceService resourceService;
//    @Resource
//    private IHotPostService hotPostService;
//    @Resource
//    private IHotPointService hotPointService;
//    /**
//     * 每分钟执行一次
//     */
//    @Scheduled(fixedRate = 24*60*60*1000)
//    public void run() {
//        var year = LocalDateTime.now().minusYears(10L).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
//        var day = LocalDateTime.now().minusDays(100L).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
//        // 事件和项目热度数据更新
//        var infoEvent = infoMapper.getEventHot(year);
//        var resEvent = resourceMapper.getEventHot(year);
//        var projectData = resourceMapper.getProjectHot(year);
//        for (HotItem hotItem : infoEvent) {
//            eventService.update(Wrappers.lambdaUpdate(Event.class).eq(Event::getId,hotItem.getId()).set(Event::getHotIndex,hotItem.getValue()).set(Event::getDiscussCount, hotItem.getDiscuss()));
//        }
//        for (HotItem hotItem : resEvent) {
//            eventService.update(Wrappers.lambdaUpdate(Event.class).eq(Event::getId,hotItem.getId()).setSql("hotIndex = hotIndex + {0},discussCount = discussCount + {1}", hotItem.getValue(),hotItem.getDiscuss()));
//        }
//        for (HotItem hotItem : projectData) {
//            projectService.update(Wrappers.lambdaUpdate(Project.class).eq(Project::getId,hotItem.getId()).setSql("hotIndex = {0},resourceCount = {1}", hotItem.getValue(),hotItem.getDiscuss()));
//        }
//        log.info("Update Event&Project HOT");
//
//        // 热文数据计算并持久化
//        var infoHot = infoMapper.getHotItem(day,0);
//        var expHot = infoMapper.getHotItem(day,1);
//        var resHot = resourceMapper.getHotItem(day);
//        var batchTime = LocalDateTime.now();
//        for (HotItem hotItem : infoHot) {
//            var hotPost = new HotPost();
//            hotPost.setBatchTime(batchTime);
//            hotPost.setTyped(0);
//            hotPost.setTargetId(hotItem.getId());
//            hotPost.setSort(hotItem.getValue());
//            hotPostService.save(hotPost);
//        }
//        for (HotItem hotItem : expHot) {
//            var hotPost = new HotPost();
//            hotPost.setBatchTime(batchTime);
//            hotPost.setTyped(1);
//            hotPost.setTargetId(hotItem.getId());
//            hotPost.setSort(hotItem.getValue());
//            hotPostService.save(hotPost);
//        }
//        for (HotItem hotItem : resHot) {
//            var hotPost = new HotPost();
//            hotPost.setBatchTime(batchTime);
//            hotPost.setTyped(5);
//            hotPost.setTargetId(hotItem.getId());
//            hotPost.setSort(hotItem.getValue());
//            hotPostService.save(hotPost);
//        }
//
//        // 热点数据
//        var nodeHot = nodeMapper.getHotItem(day);
//        var fileHot = fileMapper.getHotItem(day);
//        var eventHot = infoMapper.getEventHot(day);
//        //var eventHot2 = resourceMapper.getEventHot(day);
//        var projectHot = resourceMapper.getProjectHot(day);
//        for (HotItem hotItem : nodeHot) {
//            var hotPoint = new HotPoint();
//            hotPoint.setBatchTime(batchTime);
//            hotPoint.setTyped(3);
//            hotPoint.setTargetId(hotItem.getId());
//            hotPoint.setSort(hotItem.getValue());
//            hotPointService.save(hotPoint);
//        }
//        for (HotItem hotItem : fileHot) {
//            var hotPoint = new HotPoint();
//            hotPoint.setBatchTime(batchTime);
//            hotPoint.setTyped(8);
//            hotPoint.setTargetId(hotItem.getId());
//            hotPoint.setSort(hotItem.getValue());
//            hotPointService.save(hotPoint);
//        }
//        for (HotItem hotItem : eventHot) {
//            var hotPoint = new HotPoint();
//            hotPoint.setBatchTime(batchTime);
//            hotPoint.setTyped(2);
//            hotPoint.setTargetId(hotItem.getId());
//            hotPoint.setSort(hotItem.getValue());
//            hotPointService.save(hotPoint);
//        }
//        for (HotItem hotItem : projectHot) {
//            var hotPoint = new HotPoint();
//            hotPoint.setBatchTime(batchTime);
//            hotPoint.setTyped(4);
//            hotPoint.setTargetId(hotItem.getId());
//            hotPoint.setSort(hotItem.getValue());
//            hotPointService.save(hotPoint);
//        }
//
//        log.info("Update HOT DATA");
//    }
//}
