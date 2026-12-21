package com.hsrg.system.config;

import com.hsrg.system.common.result.R;
import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverter;
import io.swagger.v3.core.converter.ModelConverterContext;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Iterator;

/**
 * 统一 R 响应包装的 Swagger 模型：
 *
 * <p>接口返回 R&lt;List&lt;X&gt;&gt;、R&lt;XDto&gt; 时，springdoc 默认会为每个泛型组合
 * 生成 RListX、RXDto 等大量 schema。此转换器把所有 R 的泛型变体统一映射为一个
 * 名为 "R" 的 schema（result 字段为 object），避免文档里堆满 R 开头的拼名模型。</p>
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RSchemaConverter implements ModelConverter {

    private static final String SCHEMA_NAME = "R";

    @Override
    public Schema<?> resolve(AnnotatedType type, ModelConverterContext context,
                             Iterator<ModelConverter> chain) {
        if (isRType(type.getType())) {
            // 返回统一命名的 R schema，并注册到 context，避免后续再为泛型拼名
            if (context.getDefinedModels().get(SCHEMA_NAME) == null) {
                context.defineModel(SCHEMA_NAME, buildSchema());
            }
            return new Schema<>().$ref("#/components/schemas/" + SCHEMA_NAME);
        }
        return chain.hasNext() ? chain.next().resolve(type, context, chain) : null;
    }

    /** 判断是否为 R 类型：兼容 Class 与 ParameterizedType（R&lt;List&lt;X&gt;&gt; 等） */
    private boolean isRType(java.lang.reflect.Type t) {
        Class<?> raw = null;
        if (t instanceof java.lang.Class<?> clazz) {
            raw = clazz;
        } else if (t instanceof java.lang.reflect.ParameterizedType pt && pt.getRawType() instanceof Class<?> rc) {
            raw = rc;
        }
        return raw != null && R.class.isAssignableFrom(raw);
    }

    /** 构造 R 的统一结构描述 */
    private Schema<?> buildSchema() {
        ObjectSchema schema = new ObjectSchema();
        schema.name(SCHEMA_NAME);
        schema.description("统一响应包装：success=true 且 code=200 为成功，业务数据在 result");
        schema.addProperty("success", new io.swagger.v3.oas.models.media.BooleanSchema().description("是否成功"));
        schema.addProperty("code", new io.swagger.v3.oas.models.media.IntegerSchema().description("状态码，200 为成功"));
        schema.addProperty("message", new StringSchema().description("提示信息"));
        schema.addProperty("result", new ObjectSchema().description("业务数据；列表或对象，具体结构见接口说明"));
        schema.addProperty("timestamp", new io.swagger.v3.oas.models.media.NumberSchema().description("时间戳"));
        return schema;
    }
}
