package com.hsrg.system.modules.logicmenu.generator;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 逻辑菜单「自定义按钮动作」注册表（插件式，统一入口）。
 *
 * <p>前端「页面按钮」配置里可添加自定义按钮，动作从 {@link #listOptions()} 动态拉取下拉选择，
 * 新增插件后前端自动出现。每个插件的参数定义（params）供配置界面动态渲染参数表单。</p>
 */
public final class ButtonActionRegistry {

    private static final Map<String, ButtonAction> REGISTRY = new ConcurrentHashMap<>();

    static {
        // 打印当前数据：行内/工具栏均可
        register(simple("print", "打印", "both"));
        // 跳转链接：params.url 支持模板变量 {code} / {pk}
        register(new ButtonAction() {
            public String key() { return "link"; }
            public String label() { return "跳转链接"; }
            public String scope() { return "both"; }
            public List<Map<String, Object>> params() {
                return List.of(
                        param("url", "链接地址", "input", true, "支持 {code}、{pk}、{字段名} 占位符"),
                        param("target", "打开方式", "select", false, "", List.of(
                                option("_blank", "新窗口"), option("_self", "当前窗口"))));
            }
        });
        // 刷新列表：工具栏
        register(simple("reload", "刷新", "toolbar"));
        // 调用后端接口：params.url + method + body，前端 handler 发起请求
        register(new ButtonAction() {
            public String key() { return "request"; }
            public String label() { return "调用接口"; }
            public String scope() { return "both"; }
            public List<Map<String, Object>> params() {
                return List.of(
                        param("url", "接口地址", "input", true, "如 /biz/xxx/do，支持 {pk} 占位符"),
                        param("method", "请求方法", "select", false, "POST", List.of(
                                option("POST", "POST"), option("PUT", "PUT"), option("GET", "GET"))),
                        param("confirm", "确认提示", "input", false, "执行前弹确认框，留空不确认"));
            }
        });
    }

    private ButtonActionRegistry() {}

    /** 注册/覆盖一个按钮动作（扩展点） */
    public static void register(ButtonAction action) {
        REGISTRY.put(action.key().toLowerCase(Locale.ROOT), action);
    }

    public static ButtonAction get(String key) {
        return key == null ? null : REGISTRY.get(key.toLowerCase(Locale.ROOT));
    }

    /** 供前端下拉与参数渲染的元数据列表 */
    public static List<Map<String, Object>> listOptions() {
        return REGISTRY.values().stream()
                .sorted(Comparator.comparing(ButtonAction::key))
                .map(a -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("value", a.key());
                    m.put("label", a.label());
                    m.put("scope", a.scope());
                    m.put("params", a.params());
                    return m;
                })
                .collect(Collectors.toList());
    }

    // ===== 便捷构造 =====
    private static ButtonAction simple(String key, String label, String scope) {
        return new ButtonAction() {
            public String key() { return key; }
            public String label() { return label; }
            public String scope() { return scope; }
        };
    }

    private static Map<String, Object> param(String name, String label, String type,
                                             boolean required, String placeholder) {
        return param(name, label, type, required, placeholder, null);
    }

    private static Map<String, Object> param(String name, String label, String type,
                                             boolean required, String placeholder, List<Map<String, Object>> options) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("label", label);
        m.put("type", type);
        m.put("required", required);
        m.put("placeholder", placeholder);
        if (options != null) m.put("options", options);
        return m;
    }

    private static Map<String, Object> option(String value, String label) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("value", value);
        m.put("label", label);
        return m;
    }
}
