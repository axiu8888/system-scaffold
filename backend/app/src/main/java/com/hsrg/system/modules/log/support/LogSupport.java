package com.hsrg.system.modules.log.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 日志采集辅助：请求上下文、IP、User-Agent 解析、参数脱敏与截断。
 */
public final class LogSupport {

    /**
     * 敏感字段脱敏：命中字段名后把值替换为 ***
     */
    private static final Pattern SENSITIVE_FIELD = Pattern.compile(
            "(\"(?:password|pwd|oldPassword|newPassword|confirmPassword|token|refreshToken|accessToken|secret|idCard|phone|mobile)\"\\s*:\\s*)\"[^\"]*\"",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern INTRANET_172 = Pattern.compile("^172\\.(1[6-9]|2\\d|3[01])\\.");

    private LogSupport() {
    }

    public static HttpServletRequest currentRequest() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes == null ? null : attributes.getRequest();
    }

    /**
     * 取客户端真实 IP：优先 X-Forwarded-For 首个地址，其次 X-Real-IP，最后 remoteAddr。
     */
    public static String clientIp(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String ip = firstIp(request.getHeader("X-Forwarded-For"));
        if (!StringUtils.hasText(ip)) {
            ip = firstIp(request.getHeader("X-Real-IP"));
        }
        if (!StringUtils.hasText(ip)) {
            ip = request.getRemoteAddr();
        }
        if ("0:0:0:0:0:0:0:1".equals(ip)) {
            ip = "127.0.0.1";
        }
        return trim(ip, 64);
    }

    private static String firstIp(String header) {
        if (!StringUtils.hasText(header)) {
            return null;
        }
        String value = header.split(",")[0].trim();
        return "unknown".equalsIgnoreCase(value) ? null : value;
    }

    /**
     * IP 归属地。未接入离线 IP 库前只标记本机与内网，公网地址留空，不编造数据。
     */
    public static String ipLocation(String ip) {
        if (!StringUtils.hasText(ip)) {
            return null;
        }
        if (ip.startsWith("127.") || "localhost".equalsIgnoreCase(ip)) {
            return "本机";
        }
        if (ip.startsWith("10.") || ip.startsWith("192.168.")
                || ip.startsWith("169.254.") || INTRANET_172.matcher(ip).find()) {
            return "内网";
        }
        return null;
    }

    public static String browser(String userAgent) {
        if (!StringUtils.hasText(userAgent)) {
            return null;
        }
        if (userAgent.contains("Edg/")) {
            return "Edge";
        }
        if (userAgent.contains("OPR/") || userAgent.contains("Opera")) {
            return "Opera";
        }
        if (userAgent.contains("Firefox/")) {
            return "Firefox";
        }
        if (userAgent.contains("Chrome/")) {
            return "Chrome";
        }
        if (userAgent.contains("Safari/")) {
            return "Safari";
        }
        if (userAgent.contains("MSIE") || userAgent.contains("Trident")) {
            return "IE";
        }
        return "其它";
    }

    public static String os(String userAgent) {
        if (!StringUtils.hasText(userAgent)) {
            return null;
        }
        if (userAgent.contains("Windows NT")) {
            return "Windows";
        }
        if (userAgent.contains("Android")) {
            return "Android";
        }
        if (userAgent.contains("iPhone") || userAgent.contains("iPad")) {
            return "iOS";
        }
        if (userAgent.contains("Mac OS X")) {
            return "macOS";
        }
        if (userAgent.contains("Linux")) {
            return "Linux";
        }
        return "其它";
    }

    /**
     * 序列化请求参数：跳过 Servlet 对象、文件与校验结果，其余按参数名收集。
     */
    public static String serializeArgs(JoinPoint point, ObjectMapper mapper, int maxLength) {
        Object[] args = point.getArgs();
        if (args == null || args.length == 0) {
            return null;
        }
        String[] names = point.getSignature() instanceof MethodSignature signature
                ? signature.getParameterNames() : null;
        Map<String, Object> params = new LinkedHashMap<>();
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (arg == null || arg instanceof ServletRequest || arg instanceof ServletResponse
                    || arg instanceof BindingResult) {
                continue;
            }
            String name = names != null && i < names.length && names[i] != null ? names[i] : "arg" + i;
            if (arg instanceof MultipartFile file) {
                params.put(name, "[文件] " + file.getOriginalFilename() + " (" + file.getSize() + " bytes)");
            } else if (arg instanceof MultipartFile[] files) {
                params.put(name, "[文件] 共 " + files.length + " 个");
            } else if (arg instanceof InputStream || arg instanceof OutputStream) {
                params.put(name, "[流]");
            } else {
                params.put(name, arg);
            }
        }
        if (params.isEmpty()) {
            return null;
        }
        return toJson(params, mapper, maxLength);
    }

    public static String toJson(Object value, ObjectMapper mapper, int maxLength) {
        if (value == null) {
            return null;
        }
        try {
            return maskAndTruncate(mapper.writeValueAsString(value), maxLength);
        } catch (Exception e) {
            return maskAndTruncate(String.valueOf(value), maxLength);
        }
    }

    /**
     * 脱敏后截断，避免大对象撑爆 text 字段。
     */
    public static String maskAndTruncate(String text, int maxLength) {
        if (!StringUtils.hasText(text)) {
            return text;
        }
        return truncate(SENSITIVE_FIELD.matcher(text).replaceAll("$1\"***\""), maxLength);
    }

    public static String truncate(String text, int maxLength) {
        if (text == null || maxLength <= 0 || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...(已截断)";
    }

    private static String trim(String text, int maxLength) {
        return text != null && text.length() > maxLength ? text.substring(0, maxLength) : text;
    }
}
