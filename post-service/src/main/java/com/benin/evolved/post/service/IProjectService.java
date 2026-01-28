package com.benin.evolved.post.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.benin.evolved.post.model.dto.flow.FlowProject;
import com.benin.evolved.post.model.entity.Project;
import com.benin.evolved.post.model.vo.publish.ProjectItemVO;

import java.util.List;
import java.util.Set;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface IProjectService extends IService<Project> {
    List<ProjectItemVO> listItemVO(String query);
    List<FlowProject> listFlowProject(Set<Long> projectIds);
    FlowProject getFlowProject(Long projectId);
}
