package com.hsrg.spring.swagger;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;

/**
 * 历史 Springfox 兼容补丁占位（Boot3 已改用 SpringDoc，保留类名避免外部引用断裂）
 */
public class SpringfoxFixedBug implements BeanPostProcessor {

  @Override
  public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
    return bean;
  }
}
