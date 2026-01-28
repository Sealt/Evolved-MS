package com.benin.evolved.post.client;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.benin.evolved.common.utils.UserContext;
import com.benin.evolved.post.model.dto.flow.FlowUser;
import com.benin.evolved.post.model.entity.UserEvent;
import com.benin.evolved.post.model.entity.UserProject;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @Author Benin
 * @Description
 * @Since 2024/12/11 9:30
 */
@FeignClient("user-service")
public interface UserClient {

    @PostMapping("/evolve/api/user/listUserEvent") // eq.UserId
    List<UserEvent> listUserEvent();

    @PostMapping("/evolve/api/user/listUserEvent") // eq.UserId
    List<UserEvent> listUserEventInSet(@RequestBody Set<Long> ids);

    @PostMapping("/evolve/api/user/listUserEventLimit") // eq.UserId
    List<UserEvent> listUserEventLimit();

    @PostMapping("/evolve/api/user/listUserEventEqEid")
    List<UserEvent> listUserEventEqEid(@RequestBody Long eventId);

    @PostMapping("/evolve/api/user/eventIsFollow")
    Long eventIsFollow(@RequestBody Long eid);

    @PostMapping("/evolve/api/user/countEventFollow")
    Integer countEventFollow(@RequestBody Long eid);

    @PostMapping("/evolve/api/user/listUserProject") // eq.UserId
    List<UserProject> listUserProject();

    @PostMapping("/evolve/api/user/listUserProjectInSet") // eq.UserId
    List<UserProject> listUserProjectInSet(@RequestBody Set<Long> ids);

    @PostMapping("/evolve/api/user/projectIsFollow")
    Long projectIsFollow(@RequestBody Long pid);

    @PostMapping("/evolve/api/user/countProjectFollow")
    Integer countProjectFollow(@RequestBody Long pid);

    @PostMapping("/evolve/api/user/getFlowUser")
    FlowUser getFlowUser(@RequestBody Long userId);

    @PostMapping("/evolve/api/user/listFlowUser")
    List<FlowUser> listFlowUser(@RequestBody Set<Long> userIds);
}
