package com.hsrg.spring.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 抽象 Security 配置（Spring Security 6 / Boot 3：替代已移除的 WebSecurityConfigurerAdapter）
 */
public abstract class AbstractWebSecurityConfigurerAdapter {

  @Autowired
  private HttpSecurityConfigurerAdapterProcessor processor;

  @Bean
  @Order
  public SecurityFilterChain hsrgSecurityFilterChain(HttpSecurity http) throws Exception {
    processor.process(http);
    configure0(http);
    return http.build();
  }

  protected void configure0(HttpSecurity http) throws Exception {
    // subclasses override
  }

}
