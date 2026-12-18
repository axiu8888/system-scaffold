package com.hsrg.system.modules.system.controller;

import com.hsrg.spring.aop.web.AopWebPointCut;
import com.hsrg.system.common.result.R;
import com.hsrg.system.modules.system.entity.SysPermission;
import com.hsrg.system.modules.system.entity.SysPermissionDataRule;
import com.hsrg.system.modules.system.service.PermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Map;

@Tag(name = "菜单权限", description = "菜单/权限资源管理、角色与机构授权、数据规则、当前用户权限")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/sys/permission")
@RequiredArgsConstructor
public class SysPermissionController {

    private final PermissionService permissionService;

    @Operation(summary = "权限列表", description = "返回全部菜单/权限（扁平列表）")
    @GetMapping("/list")
    public R<?> list() {
        return R.ok(permissionService.listAll());
    }

    @Operation(summary = "权限树", description = "返回菜单权限树形结构")
    @GetMapping("/queryTreeList")
    public R<?> queryTreeList() {
        return R.ok(permissionService.queryTreeList());
    }

    @Operation(summary = "新增菜单权限", description = "创建菜单或按钮权限")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "权限实体")
    @PostMapping("/add")
    public R<?> add(@RequestBody SysPermission permission) {
        permissionService.add(permission);
        return R.ok("添加成功", permission.getId());
    }

    @Operation(summary = "编辑菜单权限", description = "更新菜单或按钮权限")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "权限实体（含 id）")
    @PutMapping("/edit")
    public R<?> edit(@RequestBody SysPermission permission) {
        permissionService.edit(permission);
        return R.ok("编辑成功", null);
    }

    @Operation(summary = "删除菜单权限", description = "删除指定权限节点")
    @DeleteMapping("/delete")
    public R<?> delete(
            @Parameter(description = "权限 ID") @RequestParam String id) {
        permissionService.delete(id);
        return R.ok("删除成功", null);
    }

    @Operation(summary = "批量删除菜单权限", description = "按逗号分隔 ID 批量删除")
    @DeleteMapping("/deleteBatch")
    public R<?> deleteBatch(
            @Parameter(description = "权限 ID，多个用逗号分隔") @RequestParam String ids) {
        permissionService.deleteBatch(Arrays.asList(ids.split(",")));
        return R.ok("批量删除成功", null);
    }

    @Operation(summary = "查询角色已授权限", description = "返回角色在指定应用下已分配的权限 ID")
    @GetMapping("/queryRolePermission")
    public R<?> queryRolePermission(
            @Parameter(description = "角色 ID") @RequestParam String roleId,
            @Parameter(description = "目标应用标识") @RequestParam(required = false) String targetApp) {
        return R.ok(permissionService.queryRolePermission(roleId, targetApp));
    }

    @Operation(summary = "保存角色权限", description = "为角色分配菜单权限（可传上次权限用于差量更新）")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "含 roleId、permissionIds、lastPermissionIds、targetApp")
    @PostMapping("/saveRolePermission")
    public R<?> saveRolePermission(@RequestBody Map<String, String> body) {
        permissionService.saveRolePermission(
                body.get("roleId"),
                body.get("permissionIds"),
                body.get("lastPermissionIds"),
                body.get("targetApp"));
        return R.ok("保存成功", null);
    }

    @Operation(summary = "应用菜单树", description = "按应用维度返回菜单树")
    @GetMapping("/appTree")
    public R<?> appTree() {
        return R.ok(permissionService.appTree());
    }

    @Operation(summary = "当前用户菜单权限", description = "根据 Token 返回当前用户可访问的菜单与权限")
    @GetMapping("/getUserPermissionByToken")
    public R<?> getUserPermissionByToken() {
        return R.ok(permissionService.getUserPermissionByToken());
    }

    @Operation(summary = "当前用户权限码", description = "返回当前用户按钮/接口权限标识列表")
    @GetMapping("/getPermCode")
    public R<?> getPermCode() {
        return R.ok(permissionService.getPermCode());
    }

    @Operation(summary = "权限数据规则列表", description = "查询某权限下配置的数据规则")
    @GetMapping("/getPermRuleListByPermId")
    public R<?> getPermRuleListByPermId(
            @Parameter(description = "权限 ID") @RequestParam String permissionId) {
        return R.ok(permissionService.getPermRuleListByPermId(permissionId));
    }

    @Operation(summary = "新增数据规则", description = "为权限添加数据权限规则")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "数据规则实体")
    @PostMapping("/addPermissionRule")
    public R<?> addPermissionRule(@RequestBody SysPermissionDataRule rule) {
        permissionService.addPermissionRule(rule);
        return R.ok("添加成功", null);
    }

    @Operation(summary = "编辑数据规则", description = "更新权限数据规则")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "数据规则实体（含 id）")
    @PutMapping("/editPermissionRule")
    public R<?> editPermissionRule(@RequestBody SysPermissionDataRule rule) {
        permissionService.editPermissionRule(rule);
        return R.ok("编辑成功", null);
    }

    @Operation(summary = "删除数据规则", description = "删除指定数据规则")
    @DeleteMapping("/deletePermissionRule")
    public R<?> deletePermissionRule(
            @Parameter(description = "数据规则 ID") @RequestParam String id) {
        permissionService.deletePermissionRule(id);
        return R.ok("删除成功", null);
    }

    @Operation(summary = "查询权限数据规则", description = "按权限 ID 查询关联数据规则")
    @GetMapping("/queryPermissionRule")
    public R<?> queryPermissionRule(
            @Parameter(description = "权限 ID") @RequestParam String permissionId) {
        return R.ok(permissionService.queryPermissionRule(permissionId));
    }

    @Operation(summary = "查询机构已授权限", description = "返回机构已分配的权限 ID 列表")
    @GetMapping("/queryOrgPermission")
    public R<?> queryOrgPermission(
            @Parameter(description = "机构 ID") @RequestParam String orgId) {
        return R.ok(permissionService.queryOrgPermission(orgId));
    }

    @Operation(summary = "保存机构权限", description = "为机构分配可使用的菜单权限")
    @PostMapping("/saveOrgPermission")
    public R<?> saveOrgPermission(
            @Parameter(description = "机构 ID") @RequestParam String orgId,
            @Parameter(description = "权限 ID，多个用逗号分隔") @RequestParam(required = false) String permissionIds) {
        permissionService.saveOrgPermission(orgId, permissionIds);
        return R.ok("保存成功", null);
    }
}
