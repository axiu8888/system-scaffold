package com.hsrg.system.modules.log.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.system.common.utils.SecurityUtils;
import com.hsrg.system.config.SystemLogProperties;
import com.hsrg.system.modules.log.constant.LogType;
import com.hsrg.system.modules.log.entity.SysAuditLog;
import com.hsrg.system.modules.log.mapper.SysAuditLogMapper;
import com.hsrg.system.modules.log.service.LogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LogServiceImpl implements LogService {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 取不到当前账号时的占位值，保证查不到任何记录而不是放开限制 */
    private static final String NONE = "__none__";

    private final SysAuditLogMapper auditLogMapper;
    private final SystemLogProperties properties;

    @Override
    public Page<SysAuditLog> page(long pageNo, long pageSize, String logType, String keyword,
                                  String businessType, Integer status, String beginTime, String endTime) {
        LambdaQueryWrapper<SysAuditLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysAuditLog::getTitle, keyword)
                    .or().like(SysAuditLog::getRealName, keyword)
                    .or().like(SysAuditLog::getUsername, keyword)
                    .or().like(SysAuditLog::getRequestUrl, keyword));
        }
        wrapper.eq(StringUtils.hasText(logType), SysAuditLog::getLogType, logType);
        wrapper.eq(StringUtils.hasText(businessType), SysAuditLog::getBusinessType, businessType);
        wrapper.eq(status != null, SysAuditLog::getStatus, status);
        OffsetDateTime begin = parseTime(beginTime, false);
        OffsetDateTime end = parseTime(endTime, true);
        wrapper.ge(begin != null, SysAuditLog::getCreateTime, begin);
        wrapper.le(end != null, SysAuditLog::getCreateTime, end);
        applyScope(wrapper);
        wrapper.orderByDesc(SysAuditLog::getCreateTime);
        return auditLogMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
    }

    @Override
    public SysAuditLog get(String id) {
        SysAuditLog auditLog = auditLogMapper.selectById(id);
        if (auditLog == null || !visible(auditLog)) {
            return null;
        }
        return auditLog;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        LambdaQueryWrapper<SysAuditLog> wrapper = new LambdaQueryWrapper<SysAuditLog>()
                .in(SysAuditLog::getId, ids);
        applyScope(wrapper);
        auditLogMapper.delete(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clean(String logType) {
        LambdaQueryWrapper<SysAuditLog> wrapper = new LambdaQueryWrapper<SysAuditLog>()
                .eq(StringUtils.hasText(logType), SysAuditLog::getLogType, logType);
        applyScope(wrapper);
        auditLogMapper.delete(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cleanExpired() {
        // 操作日志是审计底稿，登录日志要支撑安全事件回溯，留得更久
        OffsetDateTime operBefore = OffsetDateTime.now().minusDays(Math.max(properties.getRetentionDays(), 1));
        OffsetDateTime loginBefore = OffsetDateTime.now().minusDays(Math.max(properties.getLoginRetentionDays(), 1));
        int oper = auditLogMapper.delete(new LambdaQueryWrapper<SysAuditLog>()
                .eq(SysAuditLog::getLogType, LogType.OPER.getCode())
                .lt(SysAuditLog::getCreateTime, operBefore));
        int login = auditLogMapper.delete(new LambdaQueryWrapper<SysAuditLog>()
                .eq(SysAuditLog::getLogType, LogType.LOGIN.getCode())
                .lt(SysAuditLog::getCreateTime, loginBefore));
        log.info("清理过期日志完成，操作日志保留 {} 天删除 {} 条，登录日志保留 {} 天删除 {} 条",
                properties.getRetentionDays(), oper, properties.getLoginRetentionDays(), login);
        return oper + login;
    }

    /**
     * 非超管可见范围。两张表合并后权限规则仍按类型区分，写在同一个 OR 条件里：
     * 操作日志按机构隔离（部门主管看本部门），登录日志只能看本人（登录时没有机构，且不能探测他人账号）。
     */
    private void applyScope(LambdaQueryWrapper<SysAuditLog> wrapper) {
        if (SecurityUtils.isSuperAdmin()) {
            return;
        }
        String orgId = currentOrgId();
        String self = StringUtils.hasText(SecurityUtils.getUsername()) ? SecurityUtils.getUsername() : NONE;
        wrapper.and(w -> w
                .and(o -> {
                    o.eq(SysAuditLog::getLogType, LogType.OPER.getCode());
                    if (StringUtils.hasText(orgId)) {
                        o.eq(SysAuditLog::getOrgId, orgId);
                    } else {
                        o.isNull(SysAuditLog::getOrgId);
                    }
                })
                .or(l -> l.eq(SysAuditLog::getLogType, LogType.LOGIN.getCode())
                        .eq(SysAuditLog::getUsername, self)));
    }

    /**
     * 单条记录可见性，与 applyScope 保持同一套规则。
     */
    private boolean visible(SysAuditLog auditLog) {
        if (SecurityUtils.isSuperAdmin()) {
            return true;
        }
        if (LogType.LOGIN.getCode().equals(auditLog.getLogType())) {
            String self = SecurityUtils.getUsername();
            return StringUtils.hasText(self) && self.equals(auditLog.getUsername());
        }
        String current = currentOrgId();
        return current == null ? auditLog.getOrgId() == null : current.equals(auditLog.getOrgId());
    }

    private String currentOrgId() {
        return SecurityUtils.getLoginUser() == null ? null : SecurityUtils.getLoginUser().getOrgId();
    }

    /**
     * 支持 "yyyy-MM-dd" 与 "yyyy-MM-dd HH:mm:ss"；结束日期补到当天 23:59:59
     */
    private OffsetDateTime parseTime(String text, boolean endOfDay) {
        if (!StringUtils.hasText(text)) {
            return null;
        }
        String value = text.trim();
        if (value.length() == 10) {
            value = value + (endOfDay ? " 23:59:59" : " 00:00:00");
        }
        try {
            return LocalDateTime.parse(value, DATE_TIME)
                    .atZone(ZoneId.systemDefault())
                    .toOffsetDateTime();
        } catch (Exception e) {
            log.warn("日志查询时间格式无法解析: {}", text);
            return null;
        }
    }
}
