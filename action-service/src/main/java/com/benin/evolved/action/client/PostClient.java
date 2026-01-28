package com.benin.evolved.action.client;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.benin.evolved.action.model.entity.EvolveResource;
import com.benin.evolved.action.model.entity.Info;
import com.benin.evolved.action.model.entity.Node;
import com.benin.evolved.action.model.vo.flow.InfoVO;
import com.benin.evolved.action.model.vo.flow.NodeVO;
import com.benin.evolved.action.model.vo.flow.ResVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;

/**
 * @Author Benin
 * @Description
 * @Since 2024/12/11 20:12
 */
@FeignClient("post-service")
public interface PostClient {
    @GetMapping("/evolve/api/info/checkInfoExist")
    Boolean checkInfoExist(@RequestParam Long targetId, @RequestParam int typed);
    @GetMapping("/evolve/api/event/checkNodeExist")
    Boolean checkNodeExist(@RequestParam Long targetId);
    @GetMapping("/evolve/api/res/checkResourceExist")
    Boolean checkResourceExist(@RequestParam Long targetId);
    @GetMapping("/evolve/api/post/getPostIdsByUser")
    List<Long> getPostIdsByUser(@RequestParam("userId") Long userId);

    @GetMapping("/evolve/api/info/getInfoFlow")
    Page<InfoVO> getInfoFlow(@RequestParam Set<Long> targetIds, @RequestParam Long userId);
    @GetMapping("/evolve/api/res/getResFlow")
    Page<ResVO> getResFlow(@RequestParam Set<Long> targetIds, @RequestParam Long userId);
    @GetMapping("/evolve/api/event/getNodeFlow")
    Page<NodeVO> getNodeFlow(@RequestParam Set<Long> targetIds, @RequestParam Long userId);

    @GetMapping("/evolve/api/info/getOneInfo")
    Info getOneInfo(@RequestParam Long targetId);
    @GetMapping("/evolve/api/info/addInfoAction")
    Boolean addInfoAction(@RequestParam Long targetId,@RequestParam String action);
    @GetMapping("/evolve/api/info/minusInfoAction")
    Boolean minusInfoAction(@RequestParam Long targetId,@RequestParam String action);
    @GetMapping("/evolve/api/event/getOneNode")
    Node getOneNode(@RequestParam Long nodeId);
    @GetMapping("/evolve/api/event/addNodeAction")
    Boolean addNodeAction(@RequestParam Long targetId,@RequestParam String action);
    @GetMapping("/evolve/api/event/minusNodeAction")
    Boolean minusNodeAction(@RequestParam Long targetId,@RequestParam String action);
    @GetMapping("/evolve/api/res/getOneResource")
    EvolveResource getOneResource(@RequestParam Long targetId);
    @GetMapping("/evolve/api/res/addResourceAction")
    Boolean addResourceAction(@RequestParam Long targetId,@RequestParam String action);
    @GetMapping("/evolve/api/res/minusResourceAction")
    Boolean minusResourceAction(@RequestParam Long targetId,@RequestParam String action);

}
