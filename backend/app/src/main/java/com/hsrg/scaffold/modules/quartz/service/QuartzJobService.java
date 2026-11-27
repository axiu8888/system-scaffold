package com.hsrg.scaffold.modules.quartz.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.scaffold.modules.quartz.entity.SysQuartzJob;
import com.hsrg.scaffold.modules.quartz.entity.SysQuartzJobLog;

public interface QuartzJobService {
    IPage<SysQuartzJob> list(Page<SysQuartzJob> page, String jobName, String status);

    SysQuartzJob getById(String id);

    void add(SysQuartzJob job);

    void edit(SysQuartzJob job);

    void delete(String id);

    void changeStatus(String id, Integer status);

    void runOnce(String id);

    IPage<SysQuartzJobLog> listLogs(Page<SysQuartzJobLog> page, String jobId, Integer status);

    void clearLogs(String jobId);
}
