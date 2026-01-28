package com.benin.evolved.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.benin.evolved.model.entity.Info;
import com.baomidou.mybatisplus.extension.service.IService;
import com.benin.evolved.model.vo.flow.InfoVO;
import com.benin.evolved.model.dto.ActionData;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface IInfoService extends IService<Info> {

    IPage<InfoVO> getInfoFlow(Page<Info> page, LambdaQueryWrapper<Info> queryWrapper,Long requestUserId);
    InfoVO getInfoVO(Long targetId, Long requestUserId);
    Boolean checkExist(Long targetId,int type);
    List<ActionData> listActionData();
}
