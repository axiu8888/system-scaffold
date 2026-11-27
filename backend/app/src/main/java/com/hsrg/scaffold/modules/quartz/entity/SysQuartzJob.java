package com.hsrg.scaffold.modules.quartz.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hsrg.scaffold.common.base.BaseLogicEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 定时任务定义。status: 0=正常 -1=暂停；concurrent: 1=允许并发 0=禁止
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_quartz_job")
@Schema(description = "定时任务定义")
public class SysQuartzJob extends BaseLogicEntity {

    @Schema(description = "任务名称")
    private String jobName;

    @Schema(description = "任务分组")
    private String jobGroup;

    /** Spring Bean 调用目标，如 sampleQuartzTask.heartbeat 或 sampleQuartzTask.echo('hi') */
    @Schema(description = "调用目标：Spring Bean 方法，如 sampleQuartzTask.heartbeat 或 sampleQuartzTask.echo('hi')")
    private String invokeTarget;

    @Schema(description = "Cron 表达式")
    private String cronExpression;

    /** 0=默认 1=立即触发 2=触发一次 3=不触发 */
    @Schema(description = "错过执行策略：0 默认，1 立即触发，2 触发一次，3 不触发")
    private Integer misfirePolicy;

    @Schema(description = "是否允许并发：1 允许，0 禁止")
    private Integer concurrent;

    @Schema(description = "任务状态：0 正常（调度中），-1 暂停")
    private Integer status;

    @Schema(description = "任务参数（可选）")
    private String parameter;

    @Schema(description = "任务描述")
    private String description;
}
