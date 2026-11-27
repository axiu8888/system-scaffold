package com.hsrg.spring.swagger;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 接口文档配置（SpringDoc OpenAPI 3，替代已不兼容 Boot3 的 Springfox）
 */
@Configuration
@EnableConfigurationProperties(SwaggerApiInfo.class)
public class SwaggerConfiguration {

  @ConditionalOnMissingBean
  @Bean
  public OpenAPI openAPI(SwaggerApiInfo info) {
    SwaggerApiInfo.Contact contact = info.getContact() != null ? info.getContact() : new SwaggerApiInfo.Contact();
    return new OpenAPI().info(new Info()
        .title(info.getTitle())
        .description(info.getDescription())
        .termsOfService(info.getTermsOfServiceUrl())
        .contact(new Contact()
            .name(contact.getName())
            .url(contact.getUrl())
            .email(contact.getEmail()))
        .version(info.getVersion())
        .license(new License()
            .name(info.getLicense())
            .url(info.getLicenseUrl())));
  }

}
