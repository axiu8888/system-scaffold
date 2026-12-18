package com.hsrg.system.modules.logicmenu.generator;

import com.hsrg.system.common.utils.SecurityUtils;
import com.hsrg.system.common.utils.SnowflakeIdWorker;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * 逻辑菜单字段「值来源」注册表（插件式，统一入口）。
 *
 * <p>所有值来源——用户填写类（手工/字典/自定义选项）与系统生成类（自增/UUID/雪花/时间/当前用户）——
 * 都在此注册。前端「值来源」下拉从 {@link #listOptions()} 动态拉取，新增插件前端自动出现。</p>
 */
public final class ValueGeneratorRegistry {

    private static final Map<String, ValueGenerator> REGISTRY = new ConcurrentHashMap<>();

    static {
        // ===== 用户填写类（进表单，值由用户提供） =====
        register(user("manual", "手工填写"));
        register(user("dict", "字典下拉"));
        register(user("custom", "自定义选项"));

        // ===== 系统生成类（不进表单，新增时自动填） =====
        // 数据库自增：排除该列
        register(new ValueGenerator() {
            public String key() { return "identity"; }
            public String label() { return "自增(数据库)"; }
            public String category() { return "system"; }
            public boolean databaseGenerated() { return true; }
            public Object generate() { return null; }
        });
        register(system("uuid", "UUID(32位)", () -> UUID.randomUUID().toString().replace("-", "")));
        register(system("uuid_dash", "UUID(标准)", () -> UUID.randomUUID().toString()));
        register(system("snowflake", "雪花ID", () -> String.valueOf(SnowflakeIdWorker.nextId())));
        register(system("now", "当前时间", () -> LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        register(system("today", "当前日期", () -> LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))));
        register(system("timestamp", "当前时间戳(毫秒)", () -> String.valueOf(System.currentTimeMillis())));
        register(system("current_user_id", "当前用户ID", SecurityUtils::getUserId));
        register(system("current_username", "当前用户名", SecurityUtils::getUsername));
        register(system("current_realname", "当前用户姓名", () -> {
            var u = SecurityUtils.getLoginUser();
            return u == null ? null : u.getRealname();
        }));
        register(system("current_org_id", "当前机构ID", () -> {
            var u = SecurityUtils.getLoginUser();
            return u == null ? null : u.getOrgId();
        }));
    }

    private ValueGeneratorRegistry() {}

    /** 注册/覆盖一个值来源（扩展点） */
    public static void register(ValueGenerator generator) {
        REGISTRY.put(generator.key().toLowerCase(Locale.ROOT), generator);
    }

    public static ValueGenerator get(String key) {
        return key == null ? null : REGISTRY.get(key.toLowerCase(Locale.ROOT));
    }

    public static boolean isDatabaseGenerated(String key) {
        ValueGenerator g = get(key);
        return g != null && g.databaseGenerated();
    }

    /** 是否系统生成类（不进表单） */
    public static boolean isSystemGenerated(String key) {
        ValueGenerator g = get(key);
        return g != null && "system".equalsIgnoreCase(g.category());
    }

    /** 生成值；无生成器/系统自增/用户填写类返回 null */
    public static Object generate(String key) {
        ValueGenerator g = get(key);
        if (g == null || g.databaseGenerated() || !"system".equalsIgnoreCase(g.category())) return null;
        return g.generate();
    }

    /** 供前端下拉：value/label/category */
    public static List<Map<String, String>> listOptions() {
        List<Map<String, String>> list = new ArrayList<>();
        REGISTRY.values().stream()
                .sorted(Comparator.comparing((ValueGenerator g) -> g.category()).thenComparing(ValueGenerator::key))
                .forEach(g -> {
                    Map<String, String> m = new LinkedHashMap<>();
                    m.put("value", g.key());
                    m.put("label", g.label());
                    m.put("category", g.category());
                    list.add(m);
                });
        return list;
    }

    private static ValueGenerator user(String key, String label) {
        return simple(key, label, "user", null);
    }
    private static ValueGenerator system(String key, String label, Supplier<Object> supplier) {
        return simple(key, label, "system", supplier);
    }
    private static ValueGenerator simple(String key, String label, String category, Supplier<Object> supplier) {
        return new ValueGenerator() {
            public String key() { return key; }
            public String label() { return label; }
            public String category() { return category; }
            public Object generate() { return supplier == null ? null : supplier.get(); }
        };
    }
}
