package com.hsrg.scaffold.modules.quartz.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.scaffold.common.exception.BizException;
import com.hsrg.scaffold.common.utils.IdUtils;
import com.hsrg.scaffold.common.utils.SpringContextHolder;
import com.hsrg.scaffold.modules.quartz.constant.QuartzConstants;
import com.hsrg.scaffold.modules.quartz.entity.SysQuartzJob;
import com.hsrg.scaffold.modules.quartz.entity.SysQuartzJobLog;
import com.hsrg.scaffold.modules.quartz.mapper.SysQuartzJobLogMapper;
import com.hsrg.scaffold.modules.quartz.mapper.SysQuartzJobMapper;
import com.hsrg.scaffold.modules.quartz.service.QuartzJobService;
import com.hsrg.scaffold.modules.quartz.util.CronUtils;
import com.hsrg.scaffold.modules.quartz.util.ScheduleUtils;
import com.hsrg.scaffold.modules.recycle.service.RecycleService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobDataMap;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuartzJobServiceImpl implements QuartzJobService {

    private final Scheduler scheduler;
    private final SysQuartzJobMapper jobMapper;
    private final SysQuartzJobLogMapper jobLogMapper;
    private final RecycleService recycleService;

    @PostConstruct
    public void init() {
        try {
            scheduler.clear();
            List<SysQuartzJob> jobs = jobMapper.selectList(new LambdaQueryWrapper<SysQuartzJob>()
                    .orderByAsc(SysQuartzJob::getCreateTime));
            for (SysQuartzJob job : jobs) {
                ScheduleUtils.createScheduleJob(scheduler, job);
            }
            log.info("Quartz jobs loaded: {}", jobs.size());
        } catch (SchedulerException e) {
            throw new IllegalStateException("初始化 Quartz 任务失败", e);
        }
    }

    @Override
    public IPage<SysQuartzJob> list(Page<SysQuartzJob> page, String jobName, String status) {
        return jobMapper.selectPage(page, new LambdaQueryWrapper<SysQuartzJob>()
                .like(StringUtils.hasText(jobName), SysQuartzJob::getJobName, jobName)
                .eq(StringUtils.hasText(status), SysQuartzJob::getStatus, parseStatus(status))
                .orderByDesc(SysQuartzJob::getCreateTime));
    }

    private Integer parseStatus(String status) {
        if (!StringUtils.hasText(status)) {
            return null;
        }
        return Integer.valueOf(status);
    }

    @Override
    public SysQuartzJob getById(String id) {
        return jobMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(SysQuartzJob job) {
        validate(job, null);
        checkBeanExists(job.getInvokeTarget());
        job.setId(IdUtils.simpleUuid());
        job.setJobGroup(QuartzConstants.DEFAULT_GROUP);
        if (job.getStatus() == null) {
            job.setStatus(QuartzConstants.STATUS_NORMAL);
        }
        if (job.getConcurrent() == null) {
            job.setConcurrent(QuartzConstants.CONCURRENT_ALLOW);
        }
        if (job.getMisfirePolicy() == null) {
            job.setMisfirePolicy(QuartzConstants.MISFIRE_DEFAULT);
        }
        if (job.getDelFlag() == null) {
            job.setDelFlag(0);
        }
        jobMapper.insert(job);
        try {
            ScheduleUtils.createScheduleJob(scheduler, job);
        } catch (SchedulerException e) {
            throw new BizException("创建调度失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void edit(SysQuartzJob job) {
        if (!StringUtils.hasText(job.getId())) {
            throw new BizException("任务 ID 不能为空");
        }
        validate(job, job.getId());
        checkBeanExists(job.getInvokeTarget());
        job.setJobGroup(QuartzConstants.DEFAULT_GROUP);
        jobMapper.updateById(job);
        SysQuartzJob db = jobMapper.selectById(job.getId());
        try {
            ScheduleUtils.updateScheduleJob(scheduler, db);
        } catch (SchedulerException e) {
            throw new BizException("更新调度失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String id) {
        SysQuartzJob job = jobMapper.selectById(id);
        if (job == null) {
            return;
        }
        try {
            scheduler.deleteJob(ScheduleUtils.jobKey(job));
        } catch (SchedulerException e) {
            throw new BizException("删除调度失败: " + e.getMessage());
        }
        recycleService.moveToRecycle("sys_quartz_job", job.getId(), job.getJobName(), null, IdUtils.simpleUuid(), job);
        jobMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(String id, Integer status) {
        SysQuartzJob job = jobMapper.selectById(id);
        if (job == null) {
            throw new BizException("任务不存在");
        }
        job.setStatus(status);
        jobMapper.updateById(job);
        try {
            if (status != null && status == QuartzConstants.STATUS_NORMAL) {
                if (!scheduler.checkExists(ScheduleUtils.jobKey(job))) {
                    ScheduleUtils.createScheduleJob(scheduler, job);
                } else {
                    scheduler.resumeJob(ScheduleUtils.jobKey(job));
                }
            } else {
                scheduler.pauseJob(ScheduleUtils.jobKey(job));
            }
        } catch (SchedulerException e) {
            throw new BizException("变更状态失败: " + e.getMessage());
        }
    }

    @Override
    public void runOnce(String id) {
        SysQuartzJob job = jobMapper.selectById(id);
        if (job == null) {
            throw new BizException("任务不存在");
        }
        try {
            if (!scheduler.checkExists(ScheduleUtils.jobKey(job))) {
                ScheduleUtils.createScheduleJob(scheduler, job);
                if (job.getStatus() != null && job.getStatus() == QuartzConstants.STATUS_PAUSE) {
                    scheduler.pauseJob(ScheduleUtils.jobKey(job));
                }
            }
            JobDataMap dataMap = new JobDataMap();
            dataMap.put(QuartzConstants.JOB_DATA_KEY, job);
            scheduler.triggerJob(ScheduleUtils.jobKey(job), dataMap);
        } catch (SchedulerException e) {
            throw new BizException("立即执行失败: " + e.getMessage());
        }
    }

    @Override
    public IPage<SysQuartzJobLog> listLogs(Page<SysQuartzJobLog> page, String jobId, Integer status) {
        return jobLogMapper.selectPage(page, new LambdaQueryWrapper<SysQuartzJobLog>()
                .eq(StringUtils.hasText(jobId), SysQuartzJobLog::getJobId, jobId)
                .eq(status != null, SysQuartzJobLog::getStatus, status)
                .orderByDesc(SysQuartzJobLog::getCreateTime));
    }

    @Override
    public void clearLogs(String jobId) {
        jobLogMapper.delete(new LambdaQueryWrapper<SysQuartzJobLog>()
                .eq(StringUtils.hasText(jobId), SysQuartzJobLog::getJobId, jobId));
    }

    private void validate(SysQuartzJob job, String excludeId) {
        if (!StringUtils.hasText(job.getJobName())) {
            throw new BizException("任务名称不能为空");
        }
        if (!StringUtils.hasText(job.getInvokeTarget())) {
            throw new BizException("调用目标不能为空");
        }
        if (!job.getInvokeTarget().contains(".")) {
            throw new BizException("调用目标格式应为 beanName.methodName");
        }
        if (!CronUtils.isValid(job.getCronExpression())) {
            throw new BizException("Cron 表达式不正确");
        }
        String group = QuartzConstants.DEFAULT_GROUP;
        Long count = jobMapper.selectCount(new LambdaQueryWrapper<SysQuartzJob>()
                .eq(SysQuartzJob::getJobName, job.getJobName())
                .eq(SysQuartzJob::getJobGroup, group)
                .ne(StringUtils.hasText(excludeId), SysQuartzJob::getId, excludeId));
        if (count != null && count > 0) {
            throw new BizException("任务名称已存在");
        }
    }

    private void checkBeanExists(String invokeTarget) {
        String bean = invokeTarget.substring(0, invokeTarget.indexOf('.'));
        try {
            SpringContextHolder.getBean(bean);
        } catch (Exception e) {
            throw new BizException("调用目标 Bean 不存在: " + bean);
        }
    }
}
