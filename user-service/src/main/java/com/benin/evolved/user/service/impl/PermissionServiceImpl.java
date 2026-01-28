package com.benin.evolved.user.service.impl;

import com.benin.evolved.user.model.entity.Permission;
import com.benin.evolved.user.mapper.PermissionMapper;
import com.benin.evolved.user.service.IPermissionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements IPermissionService {

}
