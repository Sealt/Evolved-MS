package com.benin.evolved.post.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.benin.evolved.post.model.vo.flow.ResVO;
import com.benin.evolved.post.model.entity.EvolveResource;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface IResourceService extends IService<EvolveResource> {
    Page<ResVO> listResourceVO(Page<EvolveResource> page, LambdaQueryWrapper<EvolveResource> queryWrapper, Long requestUserId);

    ResVO getResVO(Long resId,Long requestUserId);

    Boolean checkExist(Long targetId);
}
