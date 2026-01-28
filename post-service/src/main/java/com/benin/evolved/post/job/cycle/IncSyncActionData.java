package com.benin.evolved.post.job.cycle;

import com.benin.evolved.post.recommend.UserBasedRecommender;
import com.benin.evolved.post.service.IInfoService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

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
        UserBasedRecommender.setActionDataList(null); // TODO 调用 infoService.listActionData()
        log.info("IncSyncActionData - Success");
    }
}
