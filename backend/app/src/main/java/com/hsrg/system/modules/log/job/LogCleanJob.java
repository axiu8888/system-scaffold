package com.hsrg.system.modules.log.job;

import com.hsrg.system.modules.log.service.LogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 日志清理：操作日志按 system.log.retention-days、登录日志按 system.log.login-retention-days 保留，超期物理删除。
 * 日志价值密度低，不做归档，直接清理。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LogCleanJob {

    private final LogService logService;

    @Scheduled(cron = "${system.log.clean-cron:0 30 3 * * ?}")
    public void clean() {
        try {
            logService.cleanExpired();
        } catch (Exception e) {
            log.warn("清理过期日志失败: {}", e.getMessage());
        }
    }
}
