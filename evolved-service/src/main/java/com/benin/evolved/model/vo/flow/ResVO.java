package com.benin.evolved.model.vo.flow;

import com.baomidou.mybatisplus.annotation.TableField;
import com.benin.evolved.handler.ArrayFilePrefixHandle;
import com.benin.evolved.model.dto.flow.FlowEvent;
import com.benin.evolved.model.dto.flow.FlowProject;
import com.benin.evolved.model.dto.flow.FlowUser;
import com.benin.evolved.model.entity.File;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/12 20:12
 */
@Data
public class ResVO {
    private Long id;
    private Long userId;
    private FlowUser user;
    private Long projectId;
    private FlowProject project;
    private FlowEvent event;
    private Long eventId;
    private ArrayList<File> fileList;
    private String content;
    private Integer resourceStatus;
    private Integer viewCount;
    private Integer likeCount;
    private Integer gainCount;
    private Integer starCount;
    private Boolean isStar;
    private Boolean isLike;
    private Integer commentStatus;
    private Integer commentCount;
    private ArrayList<String> imageList;
    private LocalDateTime publishTime;
    private String publishIp;
}
