package com.benin.evolved.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.benin.evolved.model.entity.Resource;
import com.baomidou.mybatisplus.extension.service.IService;
import com.benin.evolved.model.vo.flow.ResVO;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface IResourceService extends IService<Resource> {
    IPage<ResVO> listResourceVO(Page<Resource> page, LambdaQueryWrapper<Resource> queryWrapper,Long requestUserId);

    ResVO getResVO(Long resId,Long requestUserId);

    Boolean checkExist(Long targetId);
}
