package com.benin.evolved.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.benin.evolved.model.entity.University;
import com.benin.evolved.mapper.UniversityMapper;
import com.benin.evolved.model.vo.university.QueryUniversityVO;
import com.benin.evolved.service.IUniversityService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
@Service
public class UniversityServiceImpl extends ServiceImpl<UniversityMapper, University> implements IUniversityService {

    @Override
    public List<QueryUniversityVO> listByQuery(String query) {
        return this.baseMapper.queryList(query);
    }

}
