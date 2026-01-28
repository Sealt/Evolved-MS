package com.benin.evolved.message.client;

import com.benin.evolved.message.model.dto.flow.FlowUser;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Set;

/**
 * @Author Benin
 * @Description
 * @Since 2024/12/11 9:30
 */
@FeignClient("user-service")
public interface UserClient {

    @PostMapping("/evolve/api/user/getFlowUser")
    FlowUser getFlowUser(@RequestBody Long userId);

    @PostMapping("/evolve/api/user/listFlowUser")
    List<FlowUser> listFlowUser(@RequestBody Set<Long> userIds);
}
