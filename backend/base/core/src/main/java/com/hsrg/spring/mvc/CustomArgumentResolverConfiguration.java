package com.hsrg.spring.mvc;

import com.hsrg.spring.mvc.get.GetBodyArgumentResolver;
import com.hsrg.spring.mvc.jsonparam.JsonParamArgumentResolver;
import com.hsrg.spring.mvc.query.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class CustomArgumentResolverConfiguration {

  /**
   * 自定义参数解析
   */
  @ConditionalOnMissingBean(name = "customArgumentResolverWebMvcConfigurer")
  @Bean("customArgumentResolverWebMvcConfigurer")
  public CustomArgumentResolverWebMvcConfigurer customArgumentResolverWebMvcConfigurer(
      @Autowired(required = false) List<CustomHandlerMethodArgumentResolver> argumentResolvers) {
    return new CustomArgumentResolverWebMvcConfigurer(argumentResolvers);
  }

  /**
   * GET body 解析
   */
  @ConditionalOnMissingBean
  @Bean
  public GetBodyArgumentResolver getBodyArgumentResolver() {
    return new GetBodyArgumentResolver();
  }

  /**
   * 分页参数解析
   */
  @ConditionalOnMissingBean(name = "pageBodyArgumentResolver")
  @Bean("pageBodyArgumentResolver")
  public QueryBodyArgumentResolver pageBodyArgumentResolver() {
    return new QueryBodyArgumentResolver(PageRequest.class, PageBody.class);
  }

  /**
   * Query参数解析
   */
  @ConditionalOnMissingBean(name = "queryBodyArgumentResolver")
  @Bean("queryBodyArgumentResolver")
  public QueryBodyArgumentResolver queryBodyArgumentResolver() {
    return new QueryBodyArgumentResolver(QueryRequest.class, QueryBody.class);
  }

  /**
   * Query参数解析
   */
  @ConditionalOnMissingBean(name = "jsonParamArgumentResolver")
  @Bean("jsonParamArgumentResolver")
  public JsonParamArgumentResolver jsonParamArgumentResolver() {
    return new JsonParamArgumentResolver();
  }

}
