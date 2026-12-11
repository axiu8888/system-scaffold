package com.hsrg.system.modules.log.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hsrg.system.common.utils.SecurityUtils;
import com.hsrg.system.config.SystemLogProperties;
import com.hsrg.system.modules.log.annotation.Log;
import com.hsrg.system.modules.log.constant.BusinessType;
import com.hsrg.system.modules.log.constant.LogType;
import com.hsrg.system.modules.log.entity.SysAuditLog;
import com.hsrg.system.modules.log.support.LogSupport;
import com.hsrg.system.modules.log.support.LogWriter;
import com.hsrg.system.security.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.MDC;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Method;

/**
 * 操作日志切面。
 * 复用项目已有的 {@code @AopWebPointCut} 与 {@code @Operation(summary)}，无需给每个接口加注解：
 * 默认只记录写请求（POST/PUT/PATCH/DELETE），标题取接口摘要，业务类型按 HTTP 方法推断。
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperLogAspect {

    private static final String POINTCUT =
            "@within(com.hsrg.spring.aop.web.AopWebPointCut)"
                    + " || @annotation(com.hsrg.spring.aop.web.AopWebPointCut)";

    private final LogWriter logWriter;
    private final ObjectMapper objectMapper;
    private final SystemLogProperties properties;

    @Around(POINTCUT)
    public Object around(ProceedingJoinPoint point) throws Throwable {
        if (!properties.isEnabled()) {
            return point.proceed();
        }
        long start = System.currentTimeMillis();
        Object result = null;
        Throwable error = null;
        try {
            result = point.proceed();
            return result;
        } catch (Throwable e) {
            error = e;
            throw e;
        } finally {
            try {
                record(point, result, error, System.currentTimeMillis() - start);
            } catch (Exception e) {
                log.warn("记录操作日志失败: {}", e.getMessage());
            }
        }
    }

    private void record(ProceedingJoinPoint point, Object result, Throwable error, long cost) {
        HttpServletRequest request = LogSupport.currentRequest();
        if (request == null) {
            return;
        }
        Method method = resolveMethod(point);
        Log logAnno = findLogAnnotation(method, point.getTarget().getClass());
        if (logAnno != null && logAnno.exclude()) {
            return;
        }
        String httpMethod = request.getMethod();
        boolean writeRequest = !"GET".equalsIgnoreCase(httpMethod)
                && !"HEAD".equalsIgnoreCase(httpMethod)
                && !"OPTIONS".equalsIgnoreCase(httpMethod);
        boolean includeQuery = properties.isIncludeQuery() || (logAnno != null && logAnno.includeQuery());
        if (!writeRequest && !includeQuery) {
            return;
        }
        if (isExcluded(request.getRequestURI())) {
            return;
        }

        String userAgent = request.getHeader("User-Agent");
        SysAuditLog entity = new SysAuditLog();
        entity.setLogType(LogType.OPER.getCode());
        entity.setTitle(resolveTitle(method, logAnno));
        entity.setBusinessType(resolveType(httpMethod, logAnno));
        entity.setMethod(method.getDeclaringClass().getSimpleName() + "." + method.getName());
        entity.setRequestMethod(httpMethod);
        entity.setRequestUrl(LogSupport.truncate(request.getRequestURI(), 500));
        entity.setIp(LogSupport.clientIp(request));
        entity.setLocation(LogSupport.ipLocation(entity.getIp()));
        entity.setRequestParam(LogSupport.serializeArgs(point, objectMapper, properties.getMaxContentLength()));
        entity.setCostTime(cost);
        entity.setStatus(error == null ? 0 : 1);
        entity.setBrowser(LogSupport.browser(userAgent));
        entity.setOs(LogSupport.os(userAgent));
        entity.setUserAgent(LogSupport.truncate(userAgent, 500));
        entity.setTraceId(MDC.get("traceId"));

        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser != null) {
            entity.setUserId(loginUser.getUserId());
            entity.setUsername(loginUser.getUsername());
            entity.setRealName(StringUtils.hasText(loginUser.getRealname())
                    ? loginUser.getRealname() : loginUser.getUsername());
            entity.setOrgId(loginUser.getOrgId());
        }

        if (error != null) {
            entity.setErrorMsg(buildErrorMsg(error));
            entity.setResponseBody(LogSupport.toJson(result, objectMapper, properties.getMaxContentLength()));
        } else if (properties.isRecordResult()) {
            entity.setResponseBody(LogSupport.toJson(result, objectMapper, properties.getMaxContentLength()));
        }

        logWriter.write(entity);
    }

    private Method resolveMethod(ProceedingJoinPoint point) {
        Method signatureMethod = ((MethodSignature) point.getSignature()).getMethod();
        return AopUtils.getMostSpecificMethod(signatureMethod, point.getTarget().getClass());
    }

    private Log findLogAnnotation(Method method, Class<?> targetClass) {
        Log annotation = AnnotatedElementUtils.findMergedAnnotation(method, Log.class);
        if (annotation == null) {
            annotation = AnnotatedElementUtils.findMergedAnnotation(targetClass, Log.class);
        }
        return annotation;
    }

    private String resolveTitle(Method method, Log logAnno) {
        if (logAnno != null && StringUtils.hasText(logAnno.title())) {
            return LogSupport.truncate(logAnno.title(), 100);
        }
        Operation operation = AnnotatedElementUtils.findMergedAnnotation(method, Operation.class);
        if (operation != null && StringUtils.hasText(operation.summary())) {
            return LogSupport.truncate(operation.summary(), 100);
        }
        return method.getName();
    }

    private String resolveType(String httpMethod, Log logAnno) {
        if (logAnno != null && logAnno.type() != BusinessType.OTHER) {
            return logAnno.type().name();
        }
        return switch (httpMethod.toUpperCase()) {
            case "POST" -> BusinessType.INSERT.name();
            case "PUT", "PATCH" -> BusinessType.UPDATE.name();
            case "DELETE" -> BusinessType.DELETE.name();
            default -> BusinessType.OTHER.name();
        };
    }

    private String buildErrorMsg(Throwable error) {
        String message = error.getClass().getSimpleName()
                + (StringUtils.hasText(error.getMessage()) ? ": " + error.getMessage() : "");
        StringWriter writer = new StringWriter();
        error.printStackTrace(new PrintWriter(writer));
        return LogSupport.truncate(message + "\n" + writer, properties.getMaxContentLength());
    }

    private boolean isExcluded(String uri) {
        return properties.getExcludeUrls().stream()
                .filter(StringUtils::hasText)
                .anyMatch(uri::startsWith);
    }
}
