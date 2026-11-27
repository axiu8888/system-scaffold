package com.hsrg.scaffold.common.utils;

import com.hsrg.scaffold.config.ScaffoldSecurityProperties;
import com.hsrg.scaffold.security.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtils {

    private static ScaffoldSecurityProperties securityProperties;

    @Autowired
    public void setSecurityProperties(ScaffoldSecurityProperties securityProperties) {
        SecurityUtils.securityProperties = securityProperties;
    }

    public static LoginUser getLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof LoginUser loginUser) {
            return loginUser;
        }
        return null;
    }

    public static String getUserId() {
        LoginUser loginUser = getLoginUser();
        return loginUser != null ? loginUser.getUserId() : null;
    }

    public static String getUsername() {
        LoginUser loginUser = getLoginUser();
        return loginUser != null ? loginUser.getUsername() : null;
    }

    public static boolean isSuperAdmin() {
        LoginUser loginUser = getLoginUser();
        if (loginUser == null || securityProperties == null) {
            return false;
        }
        return securityProperties.getSuperAdmins() != null
                && securityProperties.getSuperAdmins().contains(loginUser.getUsername());
    }

    public static boolean isSuperAdmin(String username) {
        if (username == null || securityProperties == null) {
            return false;
        }
        return securityProperties.getSuperAdmins() != null
                && securityProperties.getSuperAdmins().contains(username);
    }
}
