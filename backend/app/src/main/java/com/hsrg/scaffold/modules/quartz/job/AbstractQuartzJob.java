package com.hsrg.scaffold.modules.quartz.job;

import com.hsrg.scaffold.common.utils.IdUtils;
import com.hsrg.scaffold.common.utils.SpringContextHolder;
import com.hsrg.scaffold.modules.quartz.constant.QuartzConstants;
import com.hsrg.scaffold.modules.quartz.entity.SysQuartzJob;
import com.hsrg.scaffold.modules.quartz.entity.SysQuartzJobLog;
import com.hsrg.scaffold.modules.quartz.mapper.SysQuartzJobLogMapper;
import com.hsrg.scaffold.modules.quartz.util.JobInvokeUtils;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.beans.BeanUtils;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.OffsetDateTime;

@Slf4j
public abstract class AbstractQuartzJob implements Job {

    @Override
    public void execute(JobExecutionContext context) {
        SysQuartzJob raw = (SysQuartzJob) context.getMergedJobDataMap().get(QuartzConstants.JOB_DATA_KEY);
        SysQuartzJob job = new SysQuartzJob();
        BeanUtils.copyProperties(raw, job);
        OffsetDateTime start = OffsetDateTime.now();
        try {
            before(context, job);
            doExecute(context, job);
            after(context, job, start, null);
        } catch (Exception e) {
            log.error("定时任务执行异常 jobId={} invoke={}", job.getId(), job.getInvokeTarget(), e);
            after(context, job, start, e);
        }
    }

    protected void before(JobExecutionContext context, SysQuartzJob job) {
        // hook
    }

    protected void after(JobExecutionContext context, SysQuartzJob job, OffsetDateTime start, Exception e) {
        SysQuartzJobLog jobLog = new SysQuartzJobLog();
        jobLog.setId(IdUtils.simpleUuid());
        jobLog.setJobId(job.getId());
        jobLog.setJobName(job.getJobName());
        jobLog.setJobGroup(job.getJobGroup());
        jobLog.setInvokeTarget(job.getInvokeTarget());
        jobLog.setStartTime(start);
        jobLog.setEndTime(OffsetDateTime.now());
        jobLog.setCreateTime(OffsetDateTime.now());
        long ms = java.time.Duration.between(start, jobLog.getEndTime()).toMillis();
        if (e != null) {
            jobLog.setStatus(QuartzConstants.LOG_FAIL);
            jobLog.setJobMessage(job.getJobName() + " 执行失败，耗时 " + ms + " ms");
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            String info = sw.toString();
            jobLog.setExceptionInfo(info.length() > 2000 ? info.substring(0, 2000) : info);
        } else {
            jobLog.setStatus(QuartzConstants.LOG_SUCCESS);
            jobLog.setJobMessage(job.getJobName() + " 执行成功，耗时 " + ms + " ms");
        }
        SpringContextHolder.getBean(SysQuartzJobLogMapper.class).insert(jobLog);
    }

    protected void doExecute(JobExecutionContext context, SysQuartzJob job) throws Exception {
        JobInvokeUtils.invokeMethod(job.getInvokeTarget(), job.getParameter());
    }
}
