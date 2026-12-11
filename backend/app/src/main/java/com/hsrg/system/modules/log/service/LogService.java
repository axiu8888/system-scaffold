package com.hsrg.system.modules.log.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.system.modules.log.entity.SysAuditLog;

import java.util.List;

/**
 * 审计日志。操作日志与登录日志同表，靠 logType 区分。
 */
public interface LogService {

    /**
     * 分页查询。
     *
     * @param logType oper 操作 / login 登录，为空查全部
     */
    Page<SysAuditLog> page(long pageNo, long pageSize, String logType, String keyword,
                           String businessType, Integer status, String beginTime, String endTime);

    SysAuditLog get(String id);

    void remove(List<String> ids);

    /**
     * 清空可见范围内的日志。
     *
     * @param logType oper / login，为空清空全部
     */
    void clean(String logType);

    /**
     * 清理超过保留天数的日志，返回删除条数
     */
    int cleanExpired();
}
