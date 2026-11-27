package com.hsrg.scaffold.modules.quartz.util;

import com.hsrg.scaffold.common.exception.BizException;
import com.hsrg.scaffold.common.utils.SpringContextHolder;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;
import java.util.LinkedList;
import java.util.List;

/**
 * 解析并调用任务方法。
 * <p>
 * invokeTarget 支持：
 * <ul>
 *   <li>beanName.methodName</li>
 *   <li>beanName.methodName()</li>
 *   <li>beanName.methodName('a', true, 1)</li>
 * </ul>
 * parameter 可选：
 * <ul>
 *   <li>空：无参调用（若 invokeTarget 未写括号参数）</li>
 *   <li>普通文本：作为单个 String 参数</li>
 *   <li>表达式：如 'hello' 或 'a', true, 1L</li>
 * </ul>
 * 若 invokeTarget 已带括号参数，则以 invokeTarget 为准，忽略 parameter。
 */
public final class JobInvokeUtils {
    private JobInvokeUtils() {
    }

    public static void invokeMethod(String invokeTarget) throws Exception {
        invokeMethod(invokeTarget, null);
    }

    public static void invokeMethod(String invokeTarget, String parameter) throws Exception {
        String target = StringUtils.trimWhitespace(invokeTarget);
        if (!StringUtils.hasText(target)) {
            throw new BizException("调用目标不能为空");
        }
        String beanName = beanName(target);
        String methodName = methodName(target);
        List<Object[]> params = methodParams(target);

        // invokeTarget 未写参时，再用独立 parameter 字段
        if ((params == null || params.isEmpty()) && StringUtils.hasText(parameter)) {
            params = parseParameter(parameter.trim());
        }

        Object bean = SpringContextHolder.getBean(beanName);
        if (params != null && !params.isEmpty()) {
            Method method = findMethod(bean.getClass(), methodName, getParamTypes(params));
            method.setAccessible(true);
            method.invoke(bean, getParamValues(params));
        } else {
            Method method = findMethod(bean.getClass(), methodName);
            method.setAccessible(true);
            method.invoke(bean);
        }
    }

    private static Method findMethod(Class<?> type, String name, Class<?>... paramTypes) throws NoSuchMethodException {
        try {
            return type.getMethod(name, paramTypes);
        } catch (NoSuchMethodException e) {
            return type.getDeclaredMethod(name, paramTypes);
        }
    }

    private static String beanName(String invokeTarget) {
        return invokeTarget.substring(0, invokeTarget.indexOf('.'));
    }

    private static String methodName(String invokeTarget) {
        String method = invokeTarget.substring(invokeTarget.indexOf('.') + 1);
        return method.contains("(") ? method.substring(0, method.indexOf('(')) : method;
    }

    private static List<Object[]> methodParams(String invokeTarget) {
        int left = invokeTarget.indexOf('(');
        int right = invokeTarget.lastIndexOf(')');
        if (left < 0 || right <= left) {
            return null;
        }
        return parseArgsBody(invokeTarget.substring(left + 1, right).trim());
    }

    /**
     * 独立参数字段：空=无参；纯文本=单 String；否则按表达式解析。
     */
    private static List<Object[]> parseParameter(String parameter) {
        if (!StringUtils.hasText(parameter)) {
            return null;
        }
        // 形如 'a', true, 1 或 ( 'a', true )
        String body = parameter;
        if (body.startsWith("(") && body.endsWith(")")) {
            body = body.substring(1, body.length() - 1).trim();
        }
        // 含引号 / 逗号 / 布尔 / 数字后缀 → 按表达式；否则整段当 String
        if (looksLikeExpression(body)) {
            List<Object[]> parsed = parseArgsBody(body);
            if (parsed != null && !parsed.isEmpty()) {
                return parsed;
            }
        }
        List<Object[]> single = new LinkedList<>();
        single.add(new Object[]{parameter, String.class});
        return single;
    }

    private static boolean looksLikeExpression(String body) {
        if (body.startsWith("'") || body.startsWith("\"")) {
            return true;
        }
        if (body.contains(",")) {
            return true;
        }
        if ("true".equalsIgnoreCase(body) || "false".equalsIgnoreCase(body)) {
            return true;
        }
        return body.matches("^-?\\d+[LlDd]?$") || body.matches("^-?\\d+\\.\\d+[Dd]?$");
    }

    private static List<Object[]> parseArgsBody(String body) {
        if (!StringUtils.hasText(body)) {
            return null;
        }
        String[] parts = body.split(",(?=(?:[^'\"]*['\"][^'\"]*['\"])*[^'\"]*$)");
        List<Object[]> list = new LinkedList<>();
        for (String part : parts) {
            String p = part.trim();
            if (isQuoted(p, '\'') || isQuoted(p, '"')) {
                list.add(new Object[]{p.substring(1, p.length() - 1), String.class});
            } else if ("true".equalsIgnoreCase(p) || "false".equalsIgnoreCase(p)) {
                list.add(new Object[]{Boolean.valueOf(p), Boolean.class});
            } else if (p.endsWith("L") || p.endsWith("l")) {
                list.add(new Object[]{Long.valueOf(p.substring(0, p.length() - 1)), Long.class});
            } else if (p.endsWith("D") || p.endsWith("d")) {
                list.add(new Object[]{Double.valueOf(p.substring(0, p.length() - 1)), Double.class});
            } else if (p.contains(".")) {
                list.add(new Object[]{Double.valueOf(p), Double.class});
            } else {
                list.add(new Object[]{Integer.valueOf(p), Integer.class});
            }
        }
        return list;
    }

    private static boolean isQuoted(String s, char q) {
        return s.length() >= 2 && s.charAt(0) == q && s.charAt(s.length() - 1) == q;
    }

    private static Class<?>[] getParamTypes(List<Object[]> params) {
        Class<?>[] types = new Class<?>[params.size()];
        for (int i = 0; i < params.size(); i++) {
            types[i] = (Class<?>) params.get(i)[1];
        }
        return types;
    }

    private static Object[] getParamValues(List<Object[]> params) {
        Object[] values = new Object[params.size()];
        for (int i = 0; i < params.size(); i++) {
            values[i] = params.get(i)[0];
        }
        return values;
    }
}
