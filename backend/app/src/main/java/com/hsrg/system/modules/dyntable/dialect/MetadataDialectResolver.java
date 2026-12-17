package com.hsrg.system.modules.dyntable.dialect;

import com.hsrg.system.common.exception.BizException;
import com.hsrg.system.config.DynTableProperties;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 方言选择器：根据配置 {@code system.dyntable.dialect} 从 Spring 容器中挑选对应的
 * {@link MetadataDialect} 实现。
 *
 * <p>所有方言 bean 自动注入并登记，扩展时只需新增实现类，无需改动本类。</p>
 */
@Component
public class MetadataDialectResolver {

    private final Map<String, MetadataDialect> dialects = new LinkedHashMap<>();
    private final DynTableProperties properties;

    public MetadataDialectResolver(List<MetadataDialect> beans, DynTableProperties properties) {
        for (MetadataDialect bean : beans) {
            if (bean.id() != null) {
                dialects.put(bean.id().toLowerCase(Locale.ROOT), bean);
            }
        }
        this.properties = properties;
    }

    /** 当前配置对应的方言实现 */
    public MetadataDialect current() {
        String id = properties.getDialect();
        MetadataDialect dialect = dialects.get(id == null ? "" : id.toLowerCase(Locale.ROOT));
        if (dialect == null) {
            Set<String> available = dialects.keySet();
            throw new BizException("未找到数据表方言实现: " + id + "，当前可用: " + available);
        }
        return dialect;
    }
}
