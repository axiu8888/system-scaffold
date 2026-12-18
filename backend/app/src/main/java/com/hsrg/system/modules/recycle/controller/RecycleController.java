package com.hsrg.system.modules.recycle.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.system.common.result.R;
import com.hsrg.system.modules.recycle.entity.SysRecycleArchive;
import com.hsrg.system.modules.recycle.entity.SysRecycleBin;
import com.hsrg.system.modules.recycle.service.RecycleService;
import com.hsrg.spring.aop.web.AopWebPointCut;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@Tag(name = "回收站", description = "逻辑删除数据的查询、还原、彻底清理与归档还原")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/sys/recycle")
@RequiredArgsConstructor
public class RecycleController {

    private final RecycleService recycleService;

    @Operation(summary = "分页查询回收站", description = "按表名、机构、状态筛选回收站记录；默认 status=0")
    @GetMapping("/list")
    public R<?> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") long pageNo,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") long pageSize,
            @Parameter(description = "原表名") @RequestParam(required = false) String tableName,
            @Parameter(description = "机构 ID") @RequestParam(required = false) String orgId,
            @Parameter(description = "状态：0 在回收站（默认）") @RequestParam(required = false) Integer status) {
        Page<SysRecycleBin> page = new Page<>(pageNo, pageSize);
        return R.ok(recycleService.list(page, tableName, orgId, status == null ? 0 : status));
    }

    @Operation(summary = "查看同组明细快照", description = "按 cascadeGroup 返回同组全部记录（含列表隐藏的配置子表）的原始快照")
    @GetMapping("/snapshots")
    public R<?> snapshots(
            @Parameter(description = "级联分组") @RequestParam String cascadeGroup,
            @Parameter(description = "状态：0 在回收站（默认）") @RequestParam(defaultValue = "0") int status) {
        return R.ok(recycleService.listByCascadeGroup(cascadeGroup, status));
    }

    @Operation(summary = "从回收站还原", description = "按记录 ID 还原；可指定 cascadeGroup 级联还原")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "还原请求：ids 与可选 cascadeGroup")
    @PostMapping("/restore")
    public R<?> restore(@RequestBody RestoreRequest request) {
        recycleService.restore(request.getIds(), request.getCascadeGroup());
        return R.ok("还原成功", null);
    }

    @Operation(summary = "彻底删除", description = "从回收站永久清理指定记录")
    @DeleteMapping("/purge")
    public R<?> purge(
            @Parameter(description = "回收站记录 ID，多个用逗号分隔") @RequestParam String ids) {
        recycleService.purge(splitIds(ids));
        return R.ok("清理成功", null);
    }

    @Operation(summary = "分页查询归档", description = "查询已归档的回收站数据")
    @GetMapping("/archive/list")
    public R<?> archiveList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") long pageNo,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") long pageSize,
            @Parameter(description = "原表名") @RequestParam(required = false) String tableName,
            @Parameter(description = "机构 ID") @RequestParam(required = false) String orgId) {
        Page<SysRecycleArchive> page = new Page<>(pageNo, pageSize);
        return R.ok(recycleService.listArchive(page, tableName, orgId));
    }

    @Operation(summary = "从归档还原", description = "将归档记录还原到业务表")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "还原请求：ids 与可选 cascadeGroup")
    @PostMapping("/archive/restore")
    public R<?> archiveRestore(@RequestBody RestoreRequest request) {
        recycleService.restoreFromArchive(request.getIds(), request.getCascadeGroup());
        return R.ok("从归档还原成功", null);
    }

    private List<String> splitIds(String ids) {
        return Arrays.stream(ids.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    @Data
    @Schema(description = "回收站/归档还原请求")
    public static class RestoreRequest {

        @Schema(description = "待还原记录 ID 列表")
        private List<String> ids;

        @Schema(description = "级联分组；传入时同组关联记录一并还原")
        private String cascadeGroup;
    }
}
