package com.omnichannel.crm.common.util;

import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.common.result.ResultCode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Set;

public class SecurityUtil {

    private SecurityUtil() {
    }

    public static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    public static com.omnichannel.crm.security.LoginUser getLoginUser() {
        Authentication authentication = getAuthentication();
        if (authentication == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof com.omnichannel.crm.security.LoginUser) {
            return (com.omnichannel.crm.security.LoginUser) principal;
        }
        return null;
    }

    public static Long getCurrentUserId() {
        com.omnichannel.crm.security.LoginUser loginUser = getLoginUser();
        return loginUser != null ? loginUser.getUserId() : null;
    }

    public static String getCurrentUsername() {
        com.omnichannel.crm.security.LoginUser loginUser = getLoginUser();
        return loginUser != null ? loginUser.getUsername() : null;
    }

    public static Long getCurrentDeptId() {
        com.omnichannel.crm.security.LoginUser loginUser = getLoginUser();
        return loginUser != null ? loginUser.getDeptId() : null;
    }

    public static Set<String> getCurrentPermissions() {
        com.omnichannel.crm.security.LoginUser loginUser = getLoginUser();
        return loginUser != null ? loginUser.getPermissions() : Set.of();
    }

    public static boolean hasPermission(String permission) {
        Set<String> permissions = getCurrentPermissions();
        return permissions.contains("*:*:*") || permissions.contains(permission);
    }

    public static boolean hasRole(String role) {
        com.omnichannel.crm.security.LoginUser loginUser = getLoginUser();
        if (loginUser == null) {
            return false;
        }
        return loginUser.getRoles().contains("admin") || loginUser.getRoles().contains(role);
    }

    public static Long getCurrentUserIdOrThrow() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }

    public static com.omnichannel.crm.security.LoginUser getLoginUserOrThrow() {
        com.omnichannel.crm.security.LoginUser loginUser = getLoginUser();
        if (loginUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return loginUser;
    }
}
