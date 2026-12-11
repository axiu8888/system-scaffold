package com.hsrg.system.modules.system.controller;

import com.hsrg.spring.aop.web.AopWebPointCut;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.system.common.result.R;
import com.hsrg.system.modules.system.entity.SysDictItem;
import com.hsrg.system.modules.system.service.DictService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

@Tag(name = "字典项管理", description = "数据字典项的增删改查与取值唯一性校验")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/sys/dictItem")
@RequiredArgsConstructor
public class SysDictItemController {

    private final DictService dictService;

    @Operation(summary = "分页查询字典项", description = "按字典 ID、显示文本筛选")
    @GetMapping("/list")
    public R<?> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") long pageNo,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") long pageSize,
            @Parameter(description = "所属字典 ID") @RequestParam(required = false) String dictId,
            @Parameter(description = "字典项文本") @RequestParam(required = false) String itemText) {
        return R.ok(dictService.itemList(new Page<>(pageNo, pageSize), dictId, itemText));
    }

    @Operation(summary = "新增字典项", description = "在指定字典下新增一项")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "字典项实体")
    @PostMapping("/add")
    public R<?> add(@RequestBody SysDictItem item) {
        dictService.addItem(item);
        return R.ok("添加成功", null);
    }

    @Operation(summary = "编辑字典项", description = "更新字典项")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "字典项实体（含 id）")
    @PutMapping("/edit")
    public R<?> edit(@RequestBody SysDictItem item) {
        dictService.editItem(item);
        return R.ok("编辑成功", null);
    }

    @Operation(summary = "启用/停用字典项", description = "停用后该项不再进入缓存，前端下拉不可选")
    @PutMapping("/changeStatus")
    public R<?> changeStatus(
            @Parameter(description = "字典项 ID") @RequestParam String id,
            @Parameter(description = "状态：1 启用，0 停用") @RequestParam Integer status) {
        dictService.changeItemStatus(id, status);
        return R.ok("操作成功", null);
    }

    @Operation(summary = "删除字典项", description = "删除指定字典项")
    @DeleteMapping("/delete")
    public R<?> delete(
            @Parameter(description = "字典项 ID") @RequestParam String id) {
        dictService.deleteItem(id);
        return R.ok("删除成功", null);
    }

    @Operation(summary = "批量删除字典项", description = "按逗号分隔 ID 批量删除")
    @DeleteMapping("/deleteBatch")
    public R<?> deleteBatch(
            @Parameter(description = "字典项 ID，多个用逗号分隔") @RequestParam String ids) {
        dictService.deleteItemBatch(Arrays.asList(ids.split(",")));
        return R.ok("批量删除成功", null);
    }

    @Operation(summary = "校验字典项值唯一", description = "同一字典下 itemValue 是否重复")
    @GetMapping("/dictItemCheck")
    public R<?> dictItemCheck(
            @Parameter(description = "字典 ID") @RequestParam String dictId,
            @Parameter(description = "字典项值") @RequestParam String itemValue,
            @Parameter(description = "编辑时排除的字典项 ID") @RequestParam(required = false) String id) {
        return R.ok(dictService.dictItemCheck(dictId, itemValue, id));
    }
}
