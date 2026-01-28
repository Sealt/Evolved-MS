package com.benin.evolved.post.job.once;

import com.benin.evolved.post.recommend.UserBasedRecommender;
import com.benin.evolved.post.service.IInfoService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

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
        UserBasedRecommender.setActionDataList(null); //TODO infoService.listActionData()
        log.info("CalcActionData - Success");
    }
}
