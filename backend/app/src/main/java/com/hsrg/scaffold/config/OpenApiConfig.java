package com.hsrg.scaffold.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 在已有 OpenAPI（@EnableSwaggerApi）上补充 Bearer JWT 安全方案，供 Swagger UI 授权。
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenApiCustomizer securityOpenApiCustomizer() {
        return openApi -> {
            Components components = openApi.getComponents();
            if (components == null) {
                components = new Components();
                openApi.setComponents(components);
            }
            components.addSecuritySchemes("Authorization", new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("登录后获取的 Token，格式：Bearer {token}"));
        };
    }
}
