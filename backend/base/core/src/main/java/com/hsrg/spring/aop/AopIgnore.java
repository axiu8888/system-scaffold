package com.hsrg.spring.aop;

import java.lang.annotation.*;

/**
 * 忽略
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.PARAMETER})
@Inherited
@Documented
public @interface AopIgnore {
}