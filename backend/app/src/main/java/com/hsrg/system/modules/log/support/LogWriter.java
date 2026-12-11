package com.hsrg.system.modules.log.support;

import com.hsrg.system.config.AsyncConfig;
import com.hsrg.system.modules.log.entity.SysAuditLog;
import com.hsrg.system.modules.log.mapper.SysAuditLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 日志落库。异步执行且吞掉异常，日志失败不能影响业务。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LogWriter {

    private final SysAuditLogMapper auditLogMapper;

    @Async(AsyncConfig.LOG_EXECUTOR)
    public void write(SysAuditLog auditLog) {
        try {
            auditLogMapper.insert(auditLog);
        } catch (Exception e) {
            log.warn("审计日志入库失败（{}）: {}", auditLog.getLogType(), e.getMessage());
        }
    }
}
