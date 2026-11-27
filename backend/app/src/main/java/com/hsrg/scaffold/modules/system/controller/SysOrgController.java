package com.hsrg.scaffold.modules.system.controller;

import com.hsrg.spring.aop.web.AopWebPointCut;
import com.hsrg.scaffold.common.result.R;
import com.hsrg.scaffold.modules.system.entity.SysOrg;
import com.hsrg.scaffold.modules.system.service.OrgService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Map;

@Tag(name = "组织机构", description = "机构树查询、增删改查、移动与搜索")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/sys/org")
@RequiredArgsConstructor
public class SysOrgController {

    private final OrgService orgService;

    @Operation(summary = "机构树（全部）", description = "返回完整组织机构树")
    @GetMapping("/queryTreeList")
    public R<?> queryTreeList() {
        return R.ok(orgService.queryTreeList());
    }

    @Operation(summary = "我的机构树", description = "返回当前用户有权限的机构树")
    @GetMapping("/queryMyOrgTreeList")
    public R<?> queryMyOrgTreeList() {
        return R.ok(orgService.queryMyOrgTreeList());
    }

    @Operation(summary = "异步加载机构子节点", description = "按父节点 ID 懒加载子机构")
    @GetMapping("/queryOrgTreeSync")
    public R<?> queryOrgTreeSync(
            @Parameter(description = "父机构 ID；为空加载根节点") @RequestParam(required = false) String pid) {
        return R.ok(orgService.queryOrgTreeSync(pid));
    }

    @Operation(summary = "按 ID 查询机构", description = "返回机构详情")
    @GetMapping("/queryById")
    public R<?> queryById(
            @Parameter(description = "机构 ID") @RequestParam String id) {
        return R.ok(orgService.getById(id));
    }

    @Operation(summary = "新增机构", description = "创建组织机构节点")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "机构实体")
    @PostMapping("/add")
    public R<?> add(@RequestBody SysOrg org) {
        orgService.add(org);
        return R.ok("添加成功", null);
    }

    @Operation(summary = "编辑机构", description = "更新机构信息")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "机构实体（含 id）")
    @PutMapping("/edit")
    public R<?> edit(@RequestBody SysOrg org) {
        orgService.edit(org);
        return R.ok("编辑成功", null);
    }

    @Operation(summary = "移动机构", description = "将机构移动到新的父节点下")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "含 id、parentId")
    @PutMapping("/move")
    public R<?> move(@RequestBody Map<String, String> body) {
        orgService.move(body.get("id"), body.get("parentId"));
        return R.ok("移动成功", null);
    }

    @Operation(summary = "删除机构", description = "逻辑删除机构（需无子节点等约束由业务校验）")
    @DeleteMapping("/delete")
    public R<?> delete(
            @Parameter(description = "机构 ID") @RequestParam String id) {
        orgService.delete(id);
        return R.ok("删除成功", null);
    }

    @Operation(summary = "批量删除机构", description = "按逗号分隔 ID 批量删除")
    @DeleteMapping("/deleteBatch")
    public R<?> deleteBatch(
            @Parameter(description = "机构 ID，多个用逗号分隔") @RequestParam String ids) {
        orgService.deleteBatch(Arrays.asList(ids.split(",")));
        return R.ok("批量删除成功", null);
    }

    @Operation(summary = "搜索机构", description = "按关键字模糊搜索机构")
    @GetMapping("/searchBy")
    public R<?> searchBy(
            @Parameter(description = "搜索关键字") @RequestParam String keyWord) {
        return R.ok(orgService.searchBy(keyWord));
    }

    @Operation(summary = "全部机构列表", description = "返回全部机构（扁平）")
    @GetMapping("/listAll")
    public R<?> listAll() {
        return R.ok(orgService.listAll());
    }
}
