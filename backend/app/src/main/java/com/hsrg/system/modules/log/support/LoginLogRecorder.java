package com.hsrg.system.modules.log.support;

import com.hsrg.system.modules.log.constant.BusinessType;
import com.hsrg.system.modules.log.constant.LogType;
import com.hsrg.system.modules.log.entity.SysAuditLog;
import com.hsrg.system.security.LoginUser;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 登录日志记录器。
 * 登录是匿名接口，切面拿不到用户上下文，因此在登录流程里显式埋点，
 * 但仍写入统一的审计日志表，靠 logType=login 与其他记录区分。
 */
@Component
@RequiredArgsConstructor
public class LoginLogRecorder {

    private final LogWriter logWriter;

    public void loginSuccess(LoginUser loginUser) {
        record(loginUser, BusinessType.LOGIN, "登录成功", 0, "登录成功");
    }

    public void loginFail(String username, String reason) {
        record(username, null, null, null, BusinessType.LOGIN, "登录失败", 1, reason);
    }

    public void logout(LoginUser loginUser) {
        record(loginUser, BusinessType.LOGOUT, "退出登录", 0, "退出登录");
    }

    private void record(LoginUser loginUser, BusinessType type, String title, int status, String msg) {
        record(loginUser.getUsername(), loginUser.getUserId(),
                StringUtils.hasText(loginUser.getRealname()) ? loginUser.getRealname() : loginUser.getUsername(),
                loginUser.getOrgId(), type, title, status, msg);
    }

    private void record(String username, String userId, String realName, String orgId,
                        BusinessType type, String title, int status, String msg) {
        HttpServletRequest request = LogSupport.currentRequest();
        String ip = LogSupport.clientIp(request);
        String userAgent = request == null ? null : request.getHeader("User-Agent");

        SysAuditLog entity = new SysAuditLog();
        entity.setLogType(LogType.LOGIN.getCode());
        entity.setTitle(title);
        entity.setBusinessType(type.name());
        entity.setUserId(userId);
        entity.setUsername(LogSupport.truncate(username, 64));
        entity.setRealName(LogSupport.truncate(realName, 64));
        entity.setOrgId(orgId);
        entity.setIp(ip);
        entity.setLocation(LogSupport.ipLocation(ip));
        entity.setBrowser(LogSupport.browser(userAgent));
        entity.setOs(LogSupport.os(userAgent));
        entity.setUserAgent(LogSupport.truncate(userAgent, 500));
        entity.setRequestMethod(request == null ? null : request.getMethod());
        entity.setRequestUrl(request == null ? null : LogSupport.truncate(request.getRequestURI(), 500));
        entity.setStatus(status);
        entity.setMsg(LogSupport.truncate(msg, 500));
        entity.setTraceId(MDC.get("traceId"));
        logWriter.write(entity);
    }
}
