package com.hsrg.scaffold.modules.quartz.util;

import com.hsrg.scaffold.common.exception.BizException;
import com.hsrg.scaffold.modules.quartz.constant.QuartzConstants;
import com.hsrg.scaffold.modules.quartz.entity.SysQuartzJob;
import com.hsrg.scaffold.modules.quartz.job.QuartzDisallowConcurrentExecution;
import com.hsrg.scaffold.modules.quartz.job.QuartzJobExecution;
import org.quartz.*;
import org.springframework.util.StringUtils;

public final class ScheduleUtils {
    private ScheduleUtils() {
    }

    public static JobKey jobKey(SysQuartzJob job) {
        return JobKey.jobKey(job.getId(), resolveGroup(job));
    }

    public static TriggerKey triggerKey(SysQuartzJob job) {
        return TriggerKey.triggerKey(job.getId(), resolveGroup(job));
    }

    public static String resolveGroup(SysQuartzJob job) {
        return StringUtils.hasText(job.getJobGroup()) ? job.getJobGroup() : QuartzConstants.DEFAULT_GROUP;
    }

    public static Class<? extends Job> jobClass(SysQuartzJob job) {
        Integer concurrent = job.getConcurrent();
        if (concurrent != null && concurrent == QuartzConstants.CONCURRENT_DISALLOW) {
            return QuartzDisallowConcurrentExecution.class;
        }
        return QuartzJobExecution.class;
    }

    public static void createScheduleJob(Scheduler scheduler, SysQuartzJob job) throws SchedulerException {
        if (!CronUtils.isValid(job.getCronExpression())) {
            throw new BizException("Cron 表达式不正确");
        }
        JobDetail jobDetail = JobBuilder.newJob(jobClass(job))
                .withIdentity(jobKey(job))
                .build();
        jobDetail.getJobDataMap().put(QuartzConstants.JOB_DATA_KEY, job);

        CronScheduleBuilder scheduleBuilder = CronScheduleBuilder.cronSchedule(job.getCronExpression());
        scheduleBuilder = handleMisfire(scheduleBuilder, job.getMisfirePolicy());

        CronTrigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(triggerKey(job))
                .withSchedule(scheduleBuilder)
                .build();

        if (scheduler.checkExists(jobKey(job))) {
            scheduler.deleteJob(jobKey(job));
        }
        scheduler.scheduleJob(jobDetail, trigger);

        if (job.getStatus() != null && job.getStatus() == QuartzConstants.STATUS_PAUSE) {
            scheduler.pauseJob(jobKey(job));
        }
    }

    public static void updateScheduleJob(Scheduler scheduler, SysQuartzJob job) throws SchedulerException {
        createScheduleJob(scheduler, job);
    }

    private static CronScheduleBuilder handleMisfire(CronScheduleBuilder builder, Integer policy) {
        if (policy == null) {
            return builder;
        }
        return switch (policy) {
            case QuartzConstants.MISFIRE_IGNORE_MISFIRES -> builder.withMisfireHandlingInstructionIgnoreMisfires();
            case QuartzConstants.MISFIRE_FIRE_AND_PROCEED -> builder.withMisfireHandlingInstructionFireAndProceed();
            case QuartzConstants.MISFIRE_DO_NOTHING -> builder.withMisfireHandlingInstructionDoNothing();
            default -> builder;
        };
    }
}
