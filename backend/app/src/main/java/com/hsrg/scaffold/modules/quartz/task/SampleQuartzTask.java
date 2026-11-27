package com.hsrg.scaffold.modules.quartz.task;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 示例任务 Bean。
 * <pre>
 * 调用目标：sampleQuartzTask.heartbeat   （无参）
 * 调用目标：sampleQuartzTask.echo        参数：hello
 * 调用目标：sampleQuartzTask.echo('hi')  （参数写在目标里也可）
 * </pre>
 */
@Slf4j
@Component("sampleQuartzTask")
public class SampleQuartzTask {

    public void heartbeat() {
        log.info("[Quartz] sample heartbeat at {}", java.time.OffsetDateTime.now());
    }

    public void echo(String message) {
        log.info("[Quartz] sample echo: {}", message);
    }

    public void echo(String message, Boolean enabled) {
        log.info("[Quartz] sample echo: message={}, enabled={}", message, enabled);
    }
}
