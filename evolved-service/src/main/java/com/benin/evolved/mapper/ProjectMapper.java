package com.benin.evolved.mapper;

import com.benin.evolved.model.dto.flow.FlowEvent;
import com.benin.evolved.model.dto.flow.FlowProject;
import com.benin.evolved.model.entity.Project;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.benin.evolved.model.vo.publish.EventItemVO;
import com.benin.evolved.model.vo.publish.ProjectItemVO;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Set;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface ProjectMapper extends BaseMapper<Project> {
    @Select("select * from project where projectName like concat('%',#{query},'%')")
    @ResultMap("auto.mybatis-plus_ProjectItemVO")
    List<ProjectItemVO> listItemVO(String query);

    @Select("<script> select id,projectName,icon from project where id in " +
            "<foreach collection='projectIds' item='projectId' index='index' open='(' separator=',' close=')'>" +
            "#{projectId}" +
            "</foreach>" +
            "</script>")
    @ResultMap("auto.mybatis-plus_FlowProject")
    List<FlowProject> listFlowProject(Set<Long> projectIds);

    @Select("select id,projectName,icon from project where id = #{projectId}")
    @ResultMap("auto.mybatis-plus_FlowProject")
    FlowProject getFlowProject(Long projectId);
}
