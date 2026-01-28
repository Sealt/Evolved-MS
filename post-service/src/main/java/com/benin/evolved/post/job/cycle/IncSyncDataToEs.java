//package com.benin.evolved.post.job.cycle; TODO 改造为给search提供数据
//
//import cn.hutool.core.collection.CollectionUtil;
//import com.baomidou.mybatisplus.core.toolkit.Wrappers;
//import com.benin.evolved.esdao.InfoEsDao;
//import com.benin.evolved.esdao.NodeEsDao;
//import com.benin.evolved.esdao.ResEsDao;
//import com.benin.evolved.model.dto.es.InfoEsDTO;
//import com.benin.evolved.model.dto.es.NodeEsDTO;
//import com.benin.evolved.model.dto.es.ResEsDTO;
//import com.benin.evolved.model.entity.Info;
//import com.benin.evolved.model.entity.Node;
//import com.benin.evolved.service.IInfoService;
//import com.benin.evolved.service.INodeService;
//import com.benin.evolved.service.IResourceService;
//import jakarta.annotation.Resource;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Component
//@Slf4j
//public class IncSyncDataToEs {
//    @Resource
//    private IInfoService infoService;
//    @Resource
//    private InfoEsDao infoEsDao;
//    @Resource
//    private ResEsDao resEsDao;
//    @Resource
//    private NodeEsDao nodeEsDao;
//    @Resource
//    private IResourceService resourceService;
//    @Resource
//    private INodeService nodeService;
//
//    /**
//     * 每分钟执行一次
//     */
//    @Scheduled(fixedRate = 60 * 1000)
//    public void run() {
//        // 查询近 5 分钟内的数据
//        LocalDateTime fiveMinutesAgoDate = LocalDateTime.now().minusMinutes(5L);
//
//        List<Info> infoList = infoService.list(Wrappers.lambdaQuery(Info.class).ge(Info::getPublishTime,fiveMinutesAgoDate));
//        List<com.benin.evolved.model.entity.Resource> resourceList = resourceService.list(Wrappers.lambdaQuery(com.benin.evolved.model.entity.Resource.class).ge(com.benin.evolved.model.entity.Resource::getPublishTime,fiveMinutesAgoDate));
//        List<Node> nodeList = nodeService.list(Wrappers.lambdaQuery(Node.class).ge(Node::getPublishTime,fiveMinutesAgoDate));
//        log.info("IncSync-Start");
//        if (!CollectionUtil.isEmpty(infoList)) {
//            List<InfoEsDTO> infoEsDTOList = infoList.stream().map(InfoEsDTO::objToDto).collect(Collectors.toList());
//            final int pageSize = 500;
//            int total = infoEsDTOList.size();
//            log.info("IncSync-[Info]ToEs start, total {}", total);
//            for (int i = 0; i < total; i += pageSize) {
//                int end = Math.min(i + pageSize, total);
//                log.info("sync from {} to {}", i, end);
//                infoEsDao.saveAll(infoEsDTOList.subList(i, end));
//            }
//            log.info("IncSync-[Info]ToEs end, total {}", total);
//        }
//        if (!CollectionUtil.isEmpty(resourceList)) {
//            List<ResEsDTO> resEsDTOList = resourceList.stream().map(ResEsDTO::objToDto).collect(Collectors.toList());
//            final int pageSize = 500;
//            int total = resEsDTOList.size();
//            log.info("IncSync[Res]ToEs start, total {}", total);
//            for (int i = 0; i < total; i += pageSize) {
//                int end = Math.min(i + pageSize, total);
//                log.info("sync from {} to {}", i, end);
//                resEsDao.saveAll(resEsDTOList.subList(i, end));
//            }
//            log.info("IncSync[Res]ToEs end, total {}", total);
//        }
//        if (!CollectionUtil.isEmpty(nodeList)) {
//            List<NodeEsDTO> resEsDTOList = nodeList.stream().map(NodeEsDTO::objToDto).collect(Collectors.toList());
//            final int pageSize = 500;
//            int total = resEsDTOList.size();
//            log.info("IncSync[Node]ToEs start, total {}", total);
//            for (int i = 0; i < total; i += pageSize) {
//                int end = Math.min(i + pageSize, total);
//                log.info("sync from {} to {}", i, end);
//                nodeEsDao.saveAll(resEsDTOList.subList(i, end));
//            }
//            log.info("IncSync[Node]ToEs end, total {}", total);
//        }
//        log.info("IncSync-End");
//    }
//}
