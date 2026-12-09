package com.hsrg.scaffold.security;

import com.hsrg.scaffold.config.ScaffoldSecurityProperties;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final ScaffoldSecurityProperties securityProperties;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = resolveToken(request);
        if (StringUtils.hasText(token) && jwtTokenProvider.validate(token)) {
            try {
                Claims claims = jwtTokenProvider.parse(token);
                Object refresh = claims.get("refresh");
                boolean isRefresh = Boolean.TRUE.equals(refresh) || "true".equals(String.valueOf(refresh));
                if (!isRefresh) {
                    LoginUser loginUser = new LoginUser();
                    loginUser.setUserId(claims.get("userId", String.class));
                    loginUser.setUsername(claims.get("username", String.class));
                    loginUser.setOrgId(claims.get("orgId", String.class));
                    loginUser.setTargetApp(claims.get("targetApp", String.class));
                    loginUser.setStatus(1);
                    loginUser.setAuthorities(AuthorityUtils.NO_AUTHORITIES);

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (Exception e) {
                log.debug("JWT authentication failed: {}", e.getMessage());
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }

    private String resolveToken(HttpServletRequest request) {
        String headerName = securityProperties.getJwt().getHeader();
        String token = request.getHeader(headerName);
        if (!StringUtils.hasText(token) && !"Authorization".equalsIgnoreCase(headerName)) {
            token = request.getHeader("Authorization");
        }
        if (StringUtils.hasText(token) && token.regionMatches(true, 0, "Bearer ", 0, 7)) {
            token = token.substring(7).trim();
        }
        if (!StringUtils.hasText(token)) {
            token = request.getParameter("token");
        }
        return token;
    }
}
