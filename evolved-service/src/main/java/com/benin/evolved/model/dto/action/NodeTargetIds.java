package com.benin.evolved.model.dto.action;

import com.benin.evolved.model.dto.flow.FlowUser;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

/**
 * @Author Benin
 * @Description
 * @Since 2024/5/6 21:34
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class NodeTargetIds {
    private List<NodeTargetItem> infos;
    private List<NodeTargetItem> exps;
    private List<NodeTargetItem> resources;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class NodeTargetItem {
        private TargetUser user;
        private String content;
        private Long targetId;
    }
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TargetUser {
        private String userName;
    }
}
