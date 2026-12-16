package com.hsrg.system.security;

import com.hsrg.system.common.result.R;
import com.hsrg.system.common.result.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 已认证但权限不足时的出口，返回 HTTP 403 + 项目统一响应体（code=403）。
 *
 * <p>与 {@link RestAuthenticationEntryPoint} 配合，让 401 表示「会话失效」、
 * 403 表示「已登录但没权限」，前端可以分别处理：前者清 token 跳登录，后者只提示。</p>
 */
@Slf4j
@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        log.debug("Access denied: {} {}", request.getMethod(), request.getRequestURI());
        RestAuthenticationEntryPoint.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                R.fail(ResultCode.FORBIDDEN));
    }
}
