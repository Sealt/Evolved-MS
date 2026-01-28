package com.benin.evolved.service.impl;

import com.benin.evolved.model.dto.flow.FlowProject;
import com.benin.evolved.model.entity.Project;
import com.benin.evolved.mapper.ProjectMapper;
import com.benin.evolved.model.vo.publish.EventItemVO;
import com.benin.evolved.model.vo.publish.ProjectItemVO;
import com.benin.evolved.service.IProjectService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
@Service
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements IProjectService {
    public List<ProjectItemVO> listItemVO(String query){

        return this.baseMapper.listItemVO(query);
    }

    @Override
    public List<FlowProject> listFlowProject(Set<Long> projectIds) {
        return this.baseMapper.listFlowProject(projectIds);
    }

    @Override
    public FlowProject getFlowProject(Long projectId) {
        return this.baseMapper.getFlowProject(projectId);
    }
}
