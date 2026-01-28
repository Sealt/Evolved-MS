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
import com.benin.evolved.recommend.UserBasedRecommender;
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
public class CalcActionData implements CommandLineRunner {
    @Resource
    private IInfoService infoService;

    @Override
    public void run(String... args) {
        UserBasedRecommender.setActionDataList(infoService.listActionData());
        log.info("CalcActionData - Success");
    }
}
