package com.hsrg.scaffold.modules.quartz.job;

import com.hsrg.scaffold.modules.quartz.entity.SysQuartzJob;
import org.quartz.JobExecutionContext;

/** 允许并发执行 */
public class QuartzJobExecution extends AbstractQuartzJob {
    @Override
    protected void doExecute(JobExecutionContext context, SysQuartzJob job) throws Exception {
        super.doExecute(context, job);
    }
}
