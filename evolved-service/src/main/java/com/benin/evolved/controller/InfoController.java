package com.benin.evolved.controller;

import com.benin.evolved.common.BaseResponse;
import com.benin.evolved.common.ResultUtils;
import com.benin.evolved.service.IInfoService;
import com.benin.evolved.service.IUserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
    @Resource
    IUserService userService;
    @GetMapping("/getInfo")
    BaseResponse getInfo(@RequestParam Long targetId, HttpServletRequest httpServletRequest){
        return ResultUtils.success(infoService.getInfoVO(targetId,userService.getLoginUser(httpServletRequest).getId()));
    }

}
