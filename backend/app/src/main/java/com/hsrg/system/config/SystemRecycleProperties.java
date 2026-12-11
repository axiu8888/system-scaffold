package com.hsrg.system.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "system.recycle")
public class SystemRecycleProperties {

    private int retainDays = 60;
    private boolean archiveEnabled = true;
    private String cron = "0 0 2 * * ?";
}
