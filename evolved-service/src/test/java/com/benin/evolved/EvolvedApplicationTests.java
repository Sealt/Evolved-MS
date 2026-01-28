package com.benin.evolved;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.benin.evolved.config.JacksonConfig;
import com.benin.evolved.mapper.InfoMapper;
import com.benin.evolved.model.entity.Info;
import com.benin.evolved.model.entity.User;
import com.benin.evolved.model.entity.UserEvent;
import com.benin.evolved.recommend.UserBasedRecommender;
import com.benin.evolved.service.IInfoService;
import com.benin.evolved.service.IUserService;
import com.benin.evolved.utils.OMUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.apache.mahout.cf.taste.common.TasteException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.io.IOException;
import java.util.stream.Collectors;

@SpringBootTest
@Import(JacksonConfig.class)
class EvolvedApplicationTests {
    @Resource
    private IInfoService infoService;
    @Test
    public void SimpleTest() {
        var data = infoService.page(new Page<Info>(1, -1), Wrappers.lambdaQuery(Info.class));
        System.out.println(data.getRecords().stream().map(Info::getId).collect(Collectors.toList()));
        }

}
