package com.benin.evolved.job.cycle;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.benin.evolved.esdao.InfoEsDao;
import com.benin.evolved.esdao.NodeEsDao;
import com.benin.evolved.esdao.ResEsDao;
import com.benin.evolved.model.dto.es.InfoEsDTO;
import com.benin.evolved.model.dto.es.NodeEsDTO;
import com.benin.evolved.model.dto.es.ResEsDTO;
import com.benin.evolved.model.entity.Info;
import com.benin.evolved.model.entity.Node;
import com.benin.evolved.recommend.UserBasedRecommender;
import com.benin.evolved.service.IInfoService;
import com.benin.evolved.service.INodeService;
import com.benin.evolved.service.IResourceService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
public class IncSyncActionData {
    @Resource
    private IInfoService infoService;
    /**
     * 每分钟执行一次
     */
    @Scheduled(fixedRate = 60 * 1000)
    public void run() {
        UserBasedRecommender.setActionDataList(infoService.listActionData());
        log.info("IncSyncActionData - Success");
    }
}
