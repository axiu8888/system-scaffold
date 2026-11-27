package com.hsrg.scaffold.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "scaffold.upload")
public class UploadProperties {
    /** 本地存储目录 */
    private String dir = "data/files";
    /** 对外访问前缀（相对 context-path） */
    private String urlPrefix = "/files";
    /** 单文件最大字节，默认 2MB */
    private long maxSize = 2 * 1024 * 1024;
}
