package com.benin.evolved.action.client;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.benin.evolved.action.model.dto.flow.FlowUser;
import com.benin.evolved.action.model.entity.UserEvent;
import com.benin.evolved.action.model.entity.UserFollow;
import com.benin.evolved.action.model.entity.UserProject;
import org.apache.ibatis.annotations.Param;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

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

    @GetMapping("/evolve/api/user/countUserEvent")
    Integer countUserEvent(@RequestParam Long targetId, @RequestParam Long userId);
    @GetMapping("/evolve/api/user/countUserProject")
    Integer countUserProject(@RequestParam Long targetId,@RequestParam Long userId);
    @GetMapping("/evolve/api/user/countUserFollow")
    Integer countUserFollow(@RequestParam Long targetId,@RequestParam Long userId);

    @PostMapping("/evolve/api/user/saveUserEvent")
    Boolean saveUserEvent(@RequestBody UserEvent userEvent);
    @PostMapping("/evolve/api/user/saveUserProject")
    Boolean saveUserProject(@RequestBody UserProject userProject);
    @PostMapping("/evolve/api/user/saveUserFollow")
    Boolean saveUserFollow(@RequestBody UserFollow userFollow);

    @PostMapping("/evolve/api/user/removeUserEvent")
    public Boolean removeUserEvent(@RequestBody UserEvent userEvent);
    @PostMapping("/evolve/api/user/removeUserProject")
    public Boolean removeUserProject(@RequestBody UserProject userProject);
    @PostMapping("/evolve/api/user/removeUserFollow")
    public Boolean removeUserFollow(@RequestBody UserFollow userFollow);
}
