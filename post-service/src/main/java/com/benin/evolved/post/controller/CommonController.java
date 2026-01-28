package com.benin.evolved.post.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.benin.evolved.post.model.entity.EvolveResource;
import com.benin.evolved.post.model.entity.Info;
import com.benin.evolved.post.model.entity.Node;
import com.benin.evolved.post.service.IImageService;
import com.benin.evolved.post.service.IInfoService;
import com.benin.evolved.post.service.INodeService;
import com.benin.evolved.post.service.IResourceService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author Benin
 * @Description
 * @Since 2024/12/11 15:00
 */
@RestController
@RequestMapping("/api/post")
public class CommonController {
    @Resource
    private IImageService imageService;;
    @Resource
    private IInfoService infoService;
    @Resource
    private IResourceService resourceService;
    @Resource
    private INodeService nodeService;

    @PostMapping("/uploadImage")
    public String uploadImage(@RequestPart("file") MultipartFile file, @RequestParam("userId") Long userId, @RequestParam("description") String imageType) {
        return imageService.uploadImage(file, userId, imageType);
    }

    @GetMapping("/getPostCountByUser")
    public Integer getPostCountByUser(@RequestParam("userId") Long userId) {
        var infoCount = infoService.count(Wrappers.lambdaQuery(Info.class).eq(Info::getUserId, userId));
        var resourceCount = resourceService.count(Wrappers.lambdaQuery(EvolveResource.class).eq(EvolveResource::getUserId, userId));
        return (int)(infoCount + resourceCount);
    }

    @GetMapping("/getPostIdsByUser")
    public List<Long> getPostIdsByUser(@RequestParam("userId") Long userId) {
        var infoIds = infoService.list(Wrappers.lambdaQuery(Info.class).eq(Info::getUserId, userId)).stream().map(Info::getId).toList();
        var resourceIds = resourceService.list(Wrappers.lambdaQuery(EvolveResource.class).eq(EvolveResource::getUserId, userId)).stream().map(EvolveResource::getId).toList();
        var nodeIds = nodeService.list(Wrappers.lambdaQuery(Node.class).eq(Node::getUserId, userId)).stream().map(Node::getId).toList();
        var targetIds = infoIds.stream().collect(Collectors.toList());
        targetIds.addAll(resourceIds);
        targetIds.addAll(nodeIds);
        return targetIds;
    }
}
