package com.benin.evolved.user.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @Author Benin
 * @Description
 * @Since 2024/12/11 9:30
 */
@FeignClient("action-service")
public interface ActionClient {

    @GetMapping("/evolve/api/action/getLikeCountByUser")
    Integer getLikeCountByUser(@RequestParam("userId") Long userId);
}
