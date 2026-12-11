package com.hsrg.system.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志与登录日志配置，对应 application.yml 中的 system.log。
 */
@Data
@Component
@ConfigurationProperties(prefix = "system.log")
public class SystemLogProperties {

    /** 是否开启日志记录 */
    private boolean enabled = true;

    /** 是否记录 GET 查询（默认关闭，只记写操作） */
    private boolean includeQuery = false;

    /** 是否记录成功请求的响应体（默认关闭，只记失败响应） */
    private boolean recordResult = false;

    /** 参数与异常信息的最大字符数，超出截断 */
    private int maxContentLength = 4000;

    /** 操作日志保留天数，超期由定时任务物理删除 */
    private int retentionDays = 90;

    /** 登录日志保留天数。安全事件回溯通常要求 6 个月以上，默认比操作日志留得更久 */
    private int loginRetentionDays = 180;

    /** 清理任务的 Cron，默认每天 03:30 */
    private String cleanCron = "0 30 3 * * ?";

    /** 不记录的 URL 前缀 */
    private List<String> excludeUrls = new ArrayList<>();
}
