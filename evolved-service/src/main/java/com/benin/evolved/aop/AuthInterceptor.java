package com.benin.evolved.aop;

import com.benin.evolved.annotation.AuthCheck;
import com.benin.evolved.common.ErrorCode;
import com.benin.evolved.exception.BusinessException;
import com.benin.evolved.model.entity.User;
import com.benin.evolved.model.enums.UserPermissionEnum;
import com.benin.evolved.service.IRoleService;
import com.benin.evolved.service.IUserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.List;

/**
 * @Author Benin
 * @Description
 * @Since 2024/2/23 20:36
 */
@Aspect
@Component
public class AuthInterceptor {

    @Resource
    private IUserService userService;
    @Resource
    private IRoleService roleService;
    /**
     * 执行拦截
     *
     * @param joinPoint
     * @param authCheck
     * @return
     */
    @Around("@annotation(authCheck)")
    public Object doInterceptor(ProceedingJoinPoint joinPoint, AuthCheck authCheck) throws Throwable {
        String mustPermission = authCheck.mustPermission();
        RequestAttributes requestAttributes = RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();
        // 当前登录用户
        var loginUser = userService.getLoginUser(request);
        // 检查权限是否存在
        if (StringUtils.isNotBlank(mustPermission)) { // 注解写了限定的角色 不为空进入检查
            // 通过注解写的value拿到限定权限的枚举
            UserPermissionEnum mustUserRoleEnum = UserPermissionEnum.getEnumByValue(mustPermission);
            if (mustUserRoleEnum == null) {
                throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
            }
            List<String> userPermission = loginUser.convertPermission(roleService);
            if (userPermission.contains("ban")) {
                throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
            }
            // 校验
            if (UserPermissionEnum.PUBLISH.equals(mustUserRoleEnum)) {
                if (!userPermission.contains("publish")) {
                    throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
                }
            }
            // 校验
            if (UserPermissionEnum.COMMENT.equals(mustUserRoleEnum)) {
                if (!userPermission.contains("comment")) {
                    throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
                }
            }
            // 校验
            if (UserPermissionEnum.GET.equals(mustUserRoleEnum)) {
                if (!userPermission.contains("get")) {
                    throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
                }
            }
            // 校验eventer权限
            if (UserPermissionEnum.EVENTER.equals(mustUserRoleEnum)) {
                if (!userPermission.contains("eventer")) {
                    throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
                }
            }
            // 校验project权限
            if (UserPermissionEnum.PROJECTER.equals(mustUserRoleEnum)) {
                if (!userPermission.contains("projecter")) {
                    throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
                }
            }
            // 校验manager权限
            if (UserPermissionEnum.MANAGER.equals(mustUserRoleEnum)) {
                if (!userPermission.contains("manager")) {
                    throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
                }
            }
        }
        // 通过权限校验，放行
        return joinPoint.proceed();
    }
}
