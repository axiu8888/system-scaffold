package com.hsrg.system.modules.dyntable.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.spring.aop.web.AopWebPointCut;
import com.hsrg.system.common.result.R;
import com.hsrg.system.modules.dyntable.entity.TableFieldPreset;
import com.hsrg.system.modules.dyntable.service.TableFieldPresetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "字段预设管理", description = "配置新建表时的可选字段（增删、默认选中、启停）")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/sys/table-field-preset")
@RequiredArgsConstructor
public class TableFieldPresetController {

    private final TableFieldPresetService presetService;

    @Operation(summary = "分页查询预设字段")
    @GetMapping("/list")
    public R<?> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") long pageNo,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "20") long pageSize,
            @Parameter(description = "关键字") @RequestParam(required = false) String keyword) {
        return R.ok(presetService.list(new Page<>(pageNo, pageSize), keyword));
    }

    @Operation(summary = "建表弹窗用：启用的预设字段列表", description = "按排序号返回，含是否默认选中")
    @GetMapping("/enabled")
    public R<?> enabled() {
        return R.ok(presetService.listEnabledForCreate());
    }

    @Operation(summary = "新增预设字段")
    @PostMapping("/add")
    public R<?> add(@RequestBody TableFieldPreset preset) {
        presetService.add(preset);
        return R.ok("添加成功", null);
    }

    @Operation(summary = "编辑预设字段")
    @PutMapping("/edit")
    public R<?> edit(@RequestBody TableFieldPreset preset) {
        presetService.edit(preset);
        return R.ok("保存成功", null);
    }

    @Operation(summary = "删除预设字段")
    @DeleteMapping("/delete")
    public R<?> delete(@Parameter(description = "ID") @RequestParam String id) {
        presetService.delete(id);
        return R.ok("删除成功", null);
    }

    @Operation(summary = "启用/停用")
    @PutMapping("/changeStatus")
    public R<?> changeStatus(
            @Parameter(description = "ID") @RequestParam String id,
            @Parameter(description = "状态：1 启用，0 停用") @RequestParam Integer status) {
        presetService.changeStatus(id, status);
        return R.ok("操作成功", null);
    }
}
