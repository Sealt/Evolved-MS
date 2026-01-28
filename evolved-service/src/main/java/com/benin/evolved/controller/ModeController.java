package com.benin.evolved.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.benin.evolved.annotation.AuthCheck;
import com.benin.evolved.common.BaseResponse;
import com.benin.evolved.common.ResultUtils;
import com.benin.evolved.model.entity.VerifyCode;
import com.benin.evolved.service.IBannerService;
import com.benin.evolved.service.IVerifyCodeService;
import jakarta.annotation.Resource;
import org.apache.catalina.webresources.WarResource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author Benin
 * @Description
 * @Since 2024/3/26 19:32
 */
@RestController
@RequestMapping("/api/mode")
public class ModeController {
    @Resource
    private IBannerService bannerService;
    @Resource
    private IVerifyCodeService verifyCodeService;

    @GetMapping("/getBanner")
    BaseResponse getBanner(){
        return ResultUtils.success(bannerService.list());
    }
    @GetMapping("/setBanner")
    BaseResponse setBanner(){
        return ResultUtils.success(null);
    }
    @GetMapping("/getEntry")
    BaseResponse getEntry(){
        return ResultUtils.success(null);
    }
    @GetMapping("/setEntry")
    BaseResponse setEntry(){
        return ResultUtils.success(null);
    }
    @GetMapping("/getVerifyCode")
    @AuthCheck(mustPermission = "manager")
    BaseResponse getVerifyCode(){
        return ResultUtils.success(verifyCodeService.list(Wrappers.lambdaQuery(VerifyCode.class).eq(VerifyCode::getState, 0).orderByDesc(VerifyCode::getCreateTime)));
    }
}
