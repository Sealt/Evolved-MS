package com.benin.evolved.gateway.auth;

import lombok.Data;

/**
 * @Author Benin
 * @Description
 * @Since 2024/2/23 22:14
 */
@Data
public class JwtUser {
    public Long id;
    public String[] userRole;

//    public ArrayList<String> convertPermission(IRoleService roleService) {
//        ArrayList<String> permissionAll = new ArrayList<>();
//        for (String s : userRole) {
//            List<Role> roleList = roleService.list(Wrappers.lambdaQuery(Role.class).eq(Role::getRoleId, s));
//            for (Role role : roleList) {
//                String permission = role.getPermission();
//                List<String> currentRolePermission = JSONUtil.toList(permission, String.class);
//                permissionAll.addAll(currentRolePermission);
//            }
//        }
//        return permissionAll;
//    } TODO 耦合问题待解决
}
