package com.hsrg.spring.swagger;

import com.hsrg.spring.security.url.UrlRegistryConfigurerCustomizer;
import com.hsrg.spring.security.url.UrlRegistryHttpSecurityCustomizer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

@ConditionalOnBean({
    HttpSecurity.class,
    UrlRegistryHttpSecurityCustomizer.class
})
@Configuration
public class SecurityConfiguration {

  /**
   * 忽略 swagger / springdoc 路径
   */
  @ConditionalOnMissingBean(name = "swaggerIgnorePaths")
  @Bean("swaggerIgnorePaths")
  public UrlRegistryConfigurerCustomizer swaggerIgnorePaths() {
    return registry -> {
      String[] ignorePaths = new String[]{
          "/**/*.html",
          "/**/*.css",
          "/**/*.js",
          "/**/swagger-ui.html",
          "/**/swagger-ui/**",
          "/**/v2/api-docs",
          "/**/v3/api-docs",
          "/**/v3/api-docs/**",
          "/**/swagger-resources/**",
          "/**/actuator/**",
          "/**/favicon.ico"
      };
      registry.requestMatchers(ignorePaths).permitAll();
    };
  }

}
