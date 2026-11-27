package com.hsrg.scaffold.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "scaffold.security")
public class ScaffoldSecurityProperties {

    private List<String> superAdmins = new ArrayList<>();

    private Jwt jwt = new Jwt();

    @Data
    public static class Jwt {
        private String secret;
        private long expireSeconds = 3600;
        private long refreshExpireSeconds = 604800;
        private String header = "Authorization";
    }
}
