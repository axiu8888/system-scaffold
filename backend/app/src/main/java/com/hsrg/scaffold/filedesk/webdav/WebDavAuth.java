package com.hsrg.scaffold.filedesk.webdav;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hsrg.scaffold.modules.system.entity.SysUser;
import com.hsrg.scaffold.modules.system.mapper.SysUserMapper;
import com.hsrg.scaffold.security.LoginUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * WebDAV 客户端通常发 Basic，而不是页面上的 Bearer。已经登录的请求直接沿用 JWT。
 */
@Component
@RequiredArgsConstructor
public class WebDavAuth {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public boolean ensure(HttpServletRequest request, HttpServletResponse response) {
        if (com.hsrg.scaffold.common.utils.SecurityUtils.getLoginUser() != null) {
            return true;
        }
        String header = request.getHeader("Authorization");
        if (!StringUtils.hasText(header) || !header.regionMatches(true, 0, "Basic ", 0, 6)) {
            challenge(response);
            return false;
        }
        String decoded;
        try {
            decoded = new String(Base64.getDecoder().decode(header.substring(6).trim()), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            challenge(response);
            return false;
        }
        int colon = decoded.indexOf(':');
        if (colon <= 0) {
            challenge(response);
            return false;
        }
        String username = decoded.substring(0, colon);
        String password = decoded.substring(colon + 1);
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
        if (user == null || user.getStatus() != null && user.getStatus() != 1
                || !StringUtils.hasText(user.getPassword())
                || !passwordEncoder.matches(password, user.getPassword())
                || !StringUtils.hasText(user.getOrgId())) {
            challenge(response);
            return false;
        }
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setRealname(user.getRealname());
        loginUser.setOrgId(user.getOrgId());
        loginUser.setTargetApp("web_admin");
        loginUser.setStatus(user.getStatus());
        loginUser.setAuthorities(AuthorityUtils.NO_AUTHORITIES);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities()));
        return true;
    }

    private void challenge(HttpServletResponse response) {
        response.setHeader("WWW-Authenticate", "Basic realm=\"filedesk\"");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    }
}
