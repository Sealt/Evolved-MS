package com.benin.evolved.user.service;

import com.benin.evolved.user.model.entity.University;
import com.baomidou.mybatisplus.extension.service.IService;
import com.benin.evolved.user.model.vo.university.QueryUniversityVO;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface IUniversityService extends IService<University> {
    List<QueryUniversityVO> listByQuery(String query);

}
