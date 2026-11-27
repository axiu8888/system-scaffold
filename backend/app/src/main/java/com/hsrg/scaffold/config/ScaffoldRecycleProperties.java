package com.hsrg.scaffold.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "scaffold.recycle")
public class ScaffoldRecycleProperties {

    private int retainDays = 60;
    private boolean archiveEnabled = true;
    private String cron = "0 0 2 * * ?";
}
