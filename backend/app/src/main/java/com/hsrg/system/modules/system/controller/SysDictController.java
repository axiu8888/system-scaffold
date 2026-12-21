package com.hsrg.system.modules.system.controller;

import com.hsrg.spring.aop.web.AopWebPointCut;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.system.common.result.R;
import com.hsrg.system.modules.system.entity.SysDict;
import com.hsrg.system.modules.system.service.DictService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

@Tag(name = "数据字典", description = "字典定义的增删改查、字典项查询与缓存刷新")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/sys/dict")
@RequiredArgsConstructor
public class SysDictController {

    private final DictService dictService;

    @Operation(summary = "分页查询字典", description = "按字典名称、编码筛选")
    @GetMapping("/list")
    public R<?> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") long pageNo,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") long pageSize,
            @Parameter(description = "字典名称") @RequestParam(required = false) String dictName,
            @Parameter(description = "字典编码") @RequestParam(required = false) String dictCode) {
        return R.ok(dictService.list(new Page<>(pageNo, pageSize), dictName, dictCode));
    }

    @Operation(summary = "全部字典项", description = "返回所有字典编码及其字典项映射，供前端下拉使用")
    @GetMapping("/queryAllDictItems")
    public R<?> queryAllDictItems() {
        return R.ok(dictService.queryAllDictItems());
    }

    @Operation(summary = "按编码查字典项", description = "根据字典编码获取字典项列表，同时返回该字典的默认项信息")
    @GetMapping("/getDictItems/{dictCode}")
    public R<?> getDictItems(
            @Parameter(description = "字典编码") @PathVariable String dictCode) {
        return R.ok(dictService.getDictItems(dictCode));
    }

    @Operation(summary = "设置默认项", description = "指定字典的默认字典项，并开关「启用默认项」；启用后使用该字典时默认选中该项")
    @PutMapping("/setDefault")
    public R<?> setDefault(
            @Parameter(description = "字典 ID") @RequestParam String dictId,
            @Parameter(description = "默认字典项 ID；为空表示只开关默认项") @RequestParam(required = false) String defaultItemId,
            @Parameter(description = "是否启用默认项") @RequestParam(required = false) Boolean useDefault) {
        dictService.setDefault(dictId, defaultItemId, useDefault);
        return R.ok("设置成功", null);
    }

    @Operation(summary = "字典值转文本", description = "根据字典编码与存储值返回显示文本")
    @GetMapping("/getDictText/{dictCode}/{key}")
    public R<?> getDictText(
            @Parameter(description = "字典编码") @PathVariable String dictCode,
            @Parameter(description = "字典项值") @PathVariable String key) {
        return R.ok(dictService.getDictText(dictCode, key));
    }

    @Operation(summary = "新增字典", description = "创建数据字典定义")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "字典实体")
    @PostMapping("/add")
    public R<?> add(@RequestBody SysDict dict) {
        dictService.add(dict);
        return R.ok("添加成功", null);
    }

    @Operation(summary = "编辑字典", description = "更新字典定义")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "字典实体（含 id）")
    @PutMapping("/edit")
    public R<?> edit(@RequestBody SysDict dict) {
        dictService.edit(dict);
        return R.ok("编辑成功", null);
    }

    @Operation(summary = "启用/停用字典", description = "停用后该字典的所有项不再进入缓存，前端下拉不可用")
    @PutMapping("/changeStatus")
    public R<?> changeStatus(
            @Parameter(description = "字典 ID") @RequestParam String id,
            @Parameter(description = "状态：1 启用，0 停用") @RequestParam Integer status) {
        dictService.changeDictStatus(id, status);
        return R.ok("操作成功", null);
    }

    @Operation(summary = "删除字典", description = "删除字典及其关联项（业务侧处理）")
    @DeleteMapping("/delete")
    public R<?> delete(
            @Parameter(description = "字典 ID") @RequestParam String id) {
        dictService.delete(id);
        return R.ok("删除成功", null);
    }

    @Operation(summary = "批量删除字典", description = "按逗号分隔 ID 批量删除")
    @DeleteMapping("/deleteBatch")
    public R<?> deleteBatch(
            @Parameter(description = "字典 ID，多个用逗号分隔") @RequestParam String ids) {
        dictService.deleteBatch(Arrays.asList(ids.split(",")));
        return R.ok("批量删除成功", null);
    }

    @Operation(summary = "刷新字典缓存", description = "重新加载字典缓存到 Redis/内存")
    @PostMapping("/refleshCache")
    public R<?> refreshCache() {
        dictService.refreshCache();
        return R.ok("缓存刷新成功", null);
    }

    @Operation(summary = "是否可维护公共字典项", description = "超管或系统管理员角色返回 true，供前端控制公共项只读")
    @GetMapping("/canManagePublic")
    public R<Boolean> canManagePublic() {
        return R.ok(dictService.canManagePublic());
    }
}
