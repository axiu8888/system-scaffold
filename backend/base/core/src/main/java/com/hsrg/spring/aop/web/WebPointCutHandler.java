package com.hsrg.spring.aop.web;

import com.hsrg.spring.aop.PointCutHandler;

/**
 * AOP切入点处理：前置/后置/异常/返回
 */
public interface WebPointCutHandler extends PointCutHandler, WebRequestHolder {
}
