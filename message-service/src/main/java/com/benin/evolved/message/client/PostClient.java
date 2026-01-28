package com.benin.evolved.message.client;


import com.benin.evolved.message.model.entity.Event;
import com.benin.evolved.message.model.entity.File;
import com.benin.evolved.message.model.entity.Node;
import com.benin.evolved.message.model.entity.Project;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @Author Benin
 * @Description
 * @Since 2024/12/11 9:30
 */
@FeignClient("post-service")
public interface PostClient {

    @GetMapping("/evolve/api/event/getOneEvent")
    Event getOneEvent(@RequestParam Long eventId);
    @GetMapping("/evolve/api/event/getOneNode")
    Node getOneNode(@RequestParam Long nodeId);
    @GetMapping("/evolve/api/res/getOneProject")
    Project getOneProject(@RequestParam Long projectId);
    @GetMapping("/evolve/api/res/getOneFile")
    File getOneFile(@RequestParam Long fileId);
}
