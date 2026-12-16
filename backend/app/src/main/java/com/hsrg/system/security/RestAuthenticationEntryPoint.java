package com.hsrg.system.security;

import com.hsrg.spring.JsonUtils;
import com.hsrg.system.common.result.R;
import com.hsrg.system.common.result.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 未认证（token 缺失 / 非法 / 过期）时的统一出口，返回 HTTP 401 + 项目统一响应体。
 *
 * <p>不注册这个入口时，Spring Security 的默认实现返回 HTTP 403 且响应体为空，
 * 前端无法区分「会话失效」与「权限不足」：token 过期后页面不会跳登录，
 * 只是所有请求陆续失败。</p>
 */
@Slf4j
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        log.debug("Unauthenticated request: {} {}", request.getMethod(), request.getRequestURI());
        writeJson(response, HttpServletResponse.SC_UNAUTHORIZED,
                R.fail(ResultCode.UNAUTHORIZED, "未登录或登录已过期"));
    }

    /**
     * 写统一响应体。status 与 body 里的 code 保持一致，便于前端只按其中一种判断。
     */
    static void writeJson(HttpServletResponse response, int status, Object body) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(JsonUtils.toJson(body));
    }
}
