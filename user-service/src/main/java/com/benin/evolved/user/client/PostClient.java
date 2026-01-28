package com.benin.evolved.user.client;

import com.benin.evolved.user.model.entity.Event;
import com.benin.evolved.user.model.entity.Project;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @Author Benin
 * @Description
 * @Since 2024/12/11 9:40
 */
@FeignClient("post-service")
public interface PostClient {
    @PostMapping(value = "/evolve/api/post/uploadImage",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    String uploadImage(@RequestPart("file") MultipartFile file, @RequestParam("userId") Long userId, @RequestParam("description") String imageType);
    @PostMapping("/evolve/api/event/listEvents")
    List<Event> listEvents(@RequestBody Set<Long> ids);
    @PostMapping("/evolve/api/res/listProjects")
    List<Project> listProjects(@RequestBody Set<Long> ids);
    @GetMapping("/evolve/api/post/getPostCountByUser")
    Integer getPostCountByUser(@RequestParam("userId") Long userId);
}
