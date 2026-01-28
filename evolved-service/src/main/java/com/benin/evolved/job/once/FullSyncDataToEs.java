package com.benin.evolved.job.once;

import cn.hutool.core.collection.CollectionUtil;
import com.benin.evolved.esdao.InfoEsDao;
import com.benin.evolved.esdao.NodeEsDao;
import com.benin.evolved.esdao.ResEsDao;
import com.benin.evolved.model.dto.es.InfoEsDTO;
import com.benin.evolved.model.dto.es.NodeEsDTO;
import com.benin.evolved.model.dto.es.ResEsDTO;
import com.benin.evolved.model.entity.Info;
import com.benin.evolved.model.entity.Node;
import com.benin.evolved.service.IInfoService;
import com.benin.evolved.service.INodeService;
import com.benin.evolved.service.IResourceService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author Benin
 * @Description
 * @Since 2024/5/2 17:09
 */
@Component
@Slf4j
public class FullSyncDataToEs implements CommandLineRunner {

    @Resource
    private IInfoService infoService;
    @Resource
    private InfoEsDao infoEsDao;
    @Resource
    private ResEsDao resEsDao;
    @Resource
    private NodeEsDao nodeEsDao;
    @Resource
    private IResourceService resourceService;
    @Resource
    private INodeService nodeService;

    @Override
    public void run(String... args) {
        List<Info> infoList = infoService.list();
        List<com.benin.evolved.model.entity.Resource> resourceList = resourceService.list();
        List<Node> nodeList = nodeService.list();
        if (!CollectionUtil.isEmpty(infoList)) {
            List<InfoEsDTO> infoEsDTOList = infoList.stream().map(InfoEsDTO::objToDto).collect(Collectors.toList());
            final int pageSize = 500;
            int total = infoEsDTOList.size();
            log.info("FullSync-[Info]ToEs start, total {}", total);
            for (int i = 0; i < total; i += pageSize) {
                int end = Math.min(i + pageSize, total);
                log.info("sync from {} to {}", i, end);
                infoEsDao.saveAll(infoEsDTOList.subList(i, end));
            }
            log.info("FullSync-[Info]ToEs end, total {}", total);
        }
        if (!CollectionUtil.isEmpty(resourceList)) {
            List<ResEsDTO> resEsDTOList = resourceList.stream().map(ResEsDTO::objToDto).collect(Collectors.toList());
            final int pageSize = 500;
            int total = resEsDTOList.size();
            log.info("FullSync[Res]ToEs start, total {}", total);
            for (int i = 0; i < total; i += pageSize) {
                int end = Math.min(i + pageSize, total);
                log.info("sync from {} to {}", i, end);
                resEsDao.saveAll(resEsDTOList.subList(i, end));
            }
            log.info("FullSync[Res]ToEs end, total {}", total);
        }
        if (!CollectionUtil.isEmpty(nodeList)) {
            List<NodeEsDTO> resEsDTOList = nodeList.stream().map(NodeEsDTO::objToDto).collect(Collectors.toList());
            final int pageSize = 500;
            int total = resEsDTOList.size();
            log.info("FullSync[Node]ToEs start, total {}", total);
            for (int i = 0; i < total; i += pageSize) {
                int end = Math.min(i + pageSize, total);
                log.info("sync from {} to {}", i, end);
                nodeEsDao.saveAll(resEsDTOList.subList(i, end));
            }
            log.info("FullSync[Node]ToEs end, total {}", total);
        }
    }
}
