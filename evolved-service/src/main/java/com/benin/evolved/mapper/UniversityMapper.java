package com.benin.evolved.mapper;

import com.benin.evolved.model.entity.University;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.benin.evolved.model.vo.university.QueryUniversityVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface UniversityMapper extends BaseMapper<University> {
    @Select(
            "select id,uniName from university where uniName like CONCAT('%',#{query},'%')"
    )
    List<QueryUniversityVO> queryList(String query);
}
