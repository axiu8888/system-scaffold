package com.hsrg.scaffold.modules.quartz.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.OffsetDateTime;

@Data
@TableName("sys_quartz_job_log")
@Schema(description = "定时任务执行日志")
public class SysQuartzJobLog implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "日志主键 ID")
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    @Schema(description = "关联任务 ID")
    private String jobId;

    @Schema(description = "任务名称")
    private String jobName;

    @Schema(description = "任务分组")
    private String jobGroup;

    @Schema(description = "本次调用目标")
    private String invokeTarget;

    @Schema(description = "执行结果消息")
    private String jobMessage;

    /** 0=成功 1=失败 */
    @Schema(description = "执行状态：0 成功，1 失败")
    private Integer status;

    @Schema(description = "异常堆栈/错误信息")
    private String exceptionInfo;

    @Schema(description = "开始执行时间")
    private OffsetDateTime startTime;

    @Schema(description = "结束执行时间")
    private OffsetDateTime endTime;

    @Schema(description = "日志创建时间")
    private OffsetDateTime createTime;
}
