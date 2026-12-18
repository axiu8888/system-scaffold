package com.hsrg.system.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 动态数据表管理配置。
 *
 * <p>schema 不再局限于固定白名单：可从数据库实时列出全部 schema，用户可新建；
 * 但「受保护 schema」（如 public）只读，不允许建表/改表/删表。</p>
 */
@Data
@Component
@ConfigurationProperties(prefix = "system.dyntable")
public class DynTableProperties {

    /** 总开关，关闭后所有相关接口不可用 */
    private boolean enabled = true;

    /**
     * 只读模式：true 时禁止一切 DDL（建 schema / 建表 / 改表）。
     * 前端「预览 / 拷贝 SQL」始终可用。
     */
    private boolean readOnly = false;

    /** 元数据方言标识，对应 MetadataDialect#id()，当前仅 postgresql */
    private String dialect = "postgresql";

    /**
     * 是否允许 public 作为逻辑菜单/通用 CRUD 的数据源。
     * 默认关闭；仅超级管理员可切换。运行期切换即时生效。
     */
    private boolean allowPublicAsSource = false;

    /**
     * 受保护 schema：可查看结构，但禁止编辑（建表/改表/删表）。
     * 系统 schema（pg_ 前缀、information_schema）始终自动受保护。
     */
    private List<String> protectedSchemas = new ArrayList<>(List.of("public"));

    /** 判断 schema 是否受保护（忽略大小写） */
    public boolean isProtected(String schema) {
        if (schema == null) {
            return true;
        }
        String target = schema.toLowerCase(Locale.ROOT);
        if (target.startsWith("pg_") || "information_schema".equals(target)) {
            return true;
        }
        if (protectedSchemas == null) {
            return false;
        }
        return protectedSchemas.stream()
                .anyMatch(s -> s != null && s.toLowerCase(Locale.ROOT).equals(target));
    }

    /** 保留：旧版白名单字段，兼容历史配置；当前仅作展示提示，不再限制访问 */
    private List<String> schemas = new ArrayList<>();

    /** 判断是否在白名单内（兼容旧逻辑，当前不使用） */
    public boolean isSchemaAllowed(String schema) {
        if (schema == null || schemas == null || schemas.isEmpty()) {
            return false;
        }
        String target = schema.toLowerCase(Locale.ROOT);
        return schemas.stream().anyMatch(s -> s != null && s.toLowerCase(Locale.ROOT).equals(target));
    }
}
