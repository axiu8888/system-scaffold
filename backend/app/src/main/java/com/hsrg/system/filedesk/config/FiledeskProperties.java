package com.hsrg.system.filedesk.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * 网盘存储与预览地址。apiPrefix 只用于拼给浏览器的绝对路径（页面在 /webAdmin/，接口在 /api）。
 * 控制器本身不再带这层前缀，因为应用 context-path 已经是 /api。
 */
@ConfigurationProperties(prefix = "system.filedesk")
public record FiledeskProperties(
        Storage storage,
        Ffmpeg ffmpeg,
        @DefaultValue("100") int selectStep,
        @DefaultValue("/api") String apiPrefix
) {
    public FiledeskProperties {
        if (storage == null) {
            storage = new Storage("data/filenodes", "data/temp");
        }
        if (ffmpeg == null) {
            ffmpeg = new Ffmpeg("ffmpeg");
        }
        if (selectStep <= 0) {
            selectStep = 100;
        }
    }

    public record Storage(
            @DefaultValue("data/filenodes") String root,
            @DefaultValue("data/temp") String temp
    ) {}

    public record Ffmpeg(@DefaultValue("ffmpeg") String path) {}

    public String normalizedApiPrefix() {
        String raw = apiPrefix == null ? "/api" : apiPrefix.trim();
        if (raw.isEmpty() || "/".equals(raw)) {
            return "";
        }
        if (!raw.startsWith("/")) {
            raw = "/" + raw;
        }
        while (raw.length() > 1 && raw.endsWith("/")) {
            raw = raw.substring(0, raw.length() - 1);
        }
        return raw;
    }

    public String apiPath(String suffix) {
        String path = suffix == null ? "" : suffix;
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        return normalizedApiPrefix() + path;
    }
}
