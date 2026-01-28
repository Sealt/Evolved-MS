package com.benin.evolved.post.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.benin.evolved.common.model.BaseResponse;
import com.benin.evolved.common.utils.ResultUtils;
import com.benin.evolved.common.utils.UserContext;
import com.benin.evolved.post.model.entity.Info;
import com.benin.evolved.post.model.vo.flow.InfoVO;
import com.benin.evolved.post.service.IInfoService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashSet;

/**
 * @Author Benin
 * @Description
 * @Since 2024/3/26 19:32
 */
@RestController
@RequestMapping("/api/info")
public class InfoController {

    @Resource
    IInfoService infoService;
    @GetMapping("/getInfo")
    BaseResponse getInfo(@RequestParam Long targetId, HttpServletRequest httpServletRequest){
        return ResultUtils.success(infoService.getInfoVO(targetId, UserContext.getUserId()));
    }

    // FEIGN

    @GetMapping("/checkInfoExist")
    Boolean checkExist(@RequestParam Long targetId,@RequestParam int typed){
        return infoService.checkExist(targetId,typed);
    }

    @GetMapping("/getInfoFlow")
    Page<InfoVO> getInfoFlow(@RequestParam HashSet<Long> targetIds, @RequestParam Long userId) {
        return infoService.getInfoFlow(new Page<>(0, -1), Wrappers.lambdaQuery(Info.class).in(Info::getId, targetIds),userId);

    }
    @GetMapping("/getOneInfo")
    Info getOneInfo(@RequestParam Long targetId) {
        return infoService.getOne(Wrappers.lambdaQuery(Info.class).eq(Info::getId, targetId));
    }

    @GetMapping("/addInfoAction")
    Boolean addInfoAction(@RequestParam Long targetId,@RequestParam String action) {
        if (action.equals("like")){
            var likeCount = infoService.getOne(Wrappers.lambdaQuery(Info.class).eq(Info::getId, targetId)).getLikeCount();
            return infoService.update(Wrappers.lambdaUpdate(Info.class).eq(Info::getId, targetId).set(Info::getLikeCount, likeCount + 1));
        }
        if (action.equals("star")){
            var starCount = infoService.getOne(Wrappers.lambdaQuery(Info.class).eq(Info::getId, targetId)).getStarCount();
            return infoService.update(Wrappers.lambdaUpdate(Info.class).eq(Info::getId, targetId).set(Info::getStarCount, starCount + 1));
        }
        if (action.equals("comment")){
            var commentCount = infoService.getOne(Wrappers.lambdaQuery(Info.class).eq(Info::getId, targetId)).getCommentCount();
            return infoService.update(Wrappers.lambdaUpdate(Info.class).eq(Info::getId, targetId).set(Info::getCommentCount, commentCount + 1));
        }
        return false;
    }

    @GetMapping("/minusInfoAction")
    Boolean minusInfoAction(@RequestParam Long targetId,@RequestParam String action) {
        if (action.equals("like")){
            var likeCount = infoService.getOne(Wrappers.lambdaQuery(Info.class).eq(Info::getId, targetId)).getLikeCount();
            return infoService.update(Wrappers.lambdaUpdate(Info.class).eq(Info::getId, targetId).set(Info::getLikeCount, likeCount - 1));
        }
        if (action.equals("star")){
            var starCount = infoService.getOne(Wrappers.lambdaQuery(Info.class).eq(Info::getId, targetId)).getStarCount();
            return infoService.update(Wrappers.lambdaUpdate(Info.class).eq(Info::getId, targetId).set(Info::getStarCount, starCount - 1));
        }
        if (action.equals("comment")){
            var commentCount = infoService.getOne(Wrappers.lambdaQuery(Info.class).eq(Info::getId, targetId)).getCommentCount();
            return infoService.update(Wrappers.lambdaUpdate(Info.class).eq(Info::getId, targetId).set(Info::getCommentCount, commentCount - 1));
        }
        return false;
    }
}
