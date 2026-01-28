package com.benin.evolved.message.client;

import com.benin.evolved.message.model.dto.flow.FlowUser;
import com.benin.evolved.message.model.entity.Comment;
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
@FeignClient("action-service")
public interface ActionClient {

    @PostMapping("/evolve/api/action/listComment")
    public List<Comment> listComment(@RequestBody Set<Long> commentIds);
}
