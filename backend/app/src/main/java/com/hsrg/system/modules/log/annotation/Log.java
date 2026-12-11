package com.hsrg.system.modules.log.annotation;

import com.hsrg.system.modules.log.constant.BusinessType;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志标注。
 * 不标注也能记录：切面默认读取 {@code @Operation(summary)} 作为标题，按 HTTP 方法推断业务类型。
 * 仅在需要自定义标题、覆盖业务类型、或排除某个接口时使用。
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {

    /** 日志标题，留空则取接口的 @Operation(summary) */
    String title() default "";

    /** 业务类型，OTHER 表示按 HTTP 方法自动推断 */
    BusinessType type() default BusinessType.OTHER;

    /** 是否排除记录，标在类上表示整个控制器都不记录 */
    boolean exclude() default false;

    /** 是否记录查询类请求（GET），默认不记录，避免列表查询刷爆日志表 */
    boolean includeQuery() default false;
}
