package com.benin.evolved.model.dto;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.benin.evolved.model.entity.Role;
import com.benin.evolved.service.IPermissionService;
import com.benin.evolved.service.IRoleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.Data;
import org.springframework.boot.configurationprocessor.json.JSONArray;
import org.springframework.context.annotation.Bean;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author Benin
 * @Description
 * @Since 2024/2/23 22:14
 */
@Data
public class JwtUser {
    public Long id;
    public String[] userRole;

    public ArrayList<String> convertPermission(IRoleService roleService) {
        ArrayList<String> permissionAll = new ArrayList<>();
        for (String s : userRole) {
            List<Role> roleList = roleService.list(Wrappers.lambdaQuery(Role.class).eq(Role::getRoleId, s));
            for (Role role : roleList) {
                String permission = role.getPermission();
                List<String> currentRolePermission = JSONUtil.toList(permission, String.class);
                permissionAll.addAll(currentRolePermission);
            }
        }
        return permissionAll;
    }
}
