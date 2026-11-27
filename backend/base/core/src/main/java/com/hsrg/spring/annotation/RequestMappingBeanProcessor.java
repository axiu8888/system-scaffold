package com.hsrg.spring.annotation;

import com.hsrg.core.ReflectUtils;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.BeansException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.lang.annotation.Annotation;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 处理 Controller 接口的注解
 */
public abstract class RequestMappingBeanProcessor extends AnnotationBeanProcessor implements MetadataHandler {

  public static final List<Class<? extends Annotation>> controllers
      = Collections.unmodifiableList(Arrays.asList(Controller.class, RestController.class));

  public RequestMappingBeanProcessor() {
    setMetadataHandler(this);
    setResolver(new AnnotationResolverImpl(
        Arrays.asList(
            RequestMapping.class,
            GetMapping.class,
            PostMapping.class,
            PutMapping.class,
            DeleteMapping.class,
            PatchMapping.class
        ),
        false
    ));
  }

  @Override
  public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
    Class<?> targetClass = AopUtils.getTargetClass(bean);
    if (!support(bean, beanName, targetClass)) {
      return bean;
    }
    return super.postProcessAfterInitialization(bean, beanName);
  }

  public boolean support(Object bean, String beanName, Class<?> targetClass) {
    return ReflectUtils.isAnnotationPresent(targetClass, controllers, false);
  }

  @Override
  public abstract void handle(List<AnnotationMetadata> metadatas);

}
