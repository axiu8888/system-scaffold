package com.hsrg.scaffold.modules.quartz.job;

import com.hsrg.scaffold.modules.quartz.entity.SysQuartzJob;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;

/** 禁止并发执行 */
@DisallowConcurrentExecution
public class QuartzDisallowConcurrentExecution extends AbstractQuartzJob {
    @Override
    protected void doExecute(JobExecutionContext context, SysQuartzJob job) throws Exception {
        super.doExecute(context, job);
    }
}
