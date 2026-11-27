package com.hsrg.scaffold.modules.quartz.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.scaffold.common.result.R;
import com.hsrg.scaffold.modules.quartz.entity.SysQuartzJob;
import com.hsrg.scaffold.modules.quartz.service.QuartzJobService;
import com.hsrg.spring.aop.web.AopWebPointCut;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "定时任务", description = "Quartz 任务管理、启停、立即执行与执行日志")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/sys/job")
@RequiredArgsConstructor
public class SysQuartzJobController {

    private final QuartzJobService quartzJobService;

    @Operation(summary = "分页查询任务", description = "按任务名称、状态筛选")
    @GetMapping("/list")
    public R<?> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") long pageNo,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") long pageSize,
            @Parameter(description = "任务名称") @RequestParam(required = false) String jobName,
            @Parameter(description = "任务状态：0 正常，-1 暂停") @RequestParam(required = false) String status) {
        return R.ok(quartzJobService.list(new Page<>(pageNo, pageSize), jobName, status));
    }

    @Operation(summary = "按 ID 查询任务", description = "返回定时任务详情")
    @GetMapping("/queryById")
    public R<?> queryById(
            @Parameter(description = "任务 ID") @RequestParam String id) {
        return R.ok(quartzJobService.getById(id));
    }

    @Operation(summary = "新增定时任务", description = "创建并注册 Quartz 任务")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "定时任务实体")
    @PostMapping("/add")
    public R<?> add(@RequestBody SysQuartzJob job) {
        quartzJobService.add(job);
        return R.ok("添加成功", null);
    }

    @Operation(summary = "编辑定时任务", description = "更新任务配置并刷新调度")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "定时任务实体（含 id）")
    @PutMapping("/edit")
    public R<?> edit(@RequestBody SysQuartzJob job) {
        quartzJobService.edit(job);
        return R.ok("编辑成功", null);
    }

    @Operation(summary = "删除定时任务", description = "删除任务并取消调度")
    @DeleteMapping("/delete")
    public R<?> delete(
            @Parameter(description = "任务 ID") @RequestParam String id) {
        quartzJobService.delete(id);
        return R.ok("删除成功", null);
    }

    @Operation(summary = "变更任务状态", description = "启停任务：0 正常（恢复调度），-1 暂停")
    @PutMapping("/changeStatus")
    public R<?> changeStatus(
            @Parameter(description = "任务 ID") @RequestParam String id,
            @Parameter(description = "状态：0 正常，-1 暂停") @RequestParam Integer status) {
        quartzJobService.changeStatus(id, status);
        return R.ok("状态已更新", null);
    }

    @Operation(summary = "立即执行一次", description = "触发任务立即执行（不影响原 Cron）")
    @PostMapping("/run")
    public R<?> run(
            @Parameter(description = "任务 ID") @RequestParam String id) {
        quartzJobService.runOnce(id);
        return R.ok("已触发执行", null);
    }

    @Operation(summary = "分页查询执行日志", description = "按任务、执行状态筛选日志")
    @GetMapping("/log/list")
    public R<?> logList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") long pageNo,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") long pageSize,
            @Parameter(description = "任务 ID") @RequestParam(required = false) String jobId,
            @Parameter(description = "执行状态：0 成功，1 失败") @RequestParam(required = false) Integer status) {
        return R.ok(quartzJobService.listLogs(new Page<>(pageNo, pageSize), jobId, status));
    }

    @Operation(summary = "清理执行日志", description = "清理全部或指定任务的执行日志")
    @DeleteMapping("/log/clear")
    public R<?> clearLogs(
            @Parameter(description = "任务 ID；为空则清理全部日志") @RequestParam(required = false) String jobId) {
        quartzJobService.clearLogs(jobId);
        return R.ok("日志已清理", null);
    }
}
