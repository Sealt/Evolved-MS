package com.benin.evolved.service;

import com.benin.evolved.model.dto.flow.FlowProject;
import com.benin.evolved.model.dto.flow.FlowUser;
import com.benin.evolved.model.entity.Project;
import com.baomidou.mybatisplus.extension.service.IService;
import com.benin.evolved.model.vo.publish.EventItemVO;
import com.benin.evolved.model.vo.publish.ProjectItemVO;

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
