package com.hsrg.scaffold.modules.system.controller;

import com.hsrg.spring.aop.web.AopWebPointCut;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.scaffold.common.result.R;
import com.hsrg.scaffold.modules.system.entity.SysRole;
import com.hsrg.scaffold.modules.system.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Map;

@Tag(name = "角色管理", description = "系统角色的增删改查、可用性校验与数据规则配置")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/sys/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final RoleService roleService;

    @Operation(summary = "分页查询角色", description = "按角色名、编码、机构筛选")
    @GetMapping("/list")
    public R<?> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") long pageNo,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") long pageSize,
            @Parameter(description = "角色名称") @RequestParam(required = false) String roleName,
            @Parameter(description = "角色编码") @RequestParam(required = false) String roleCode,
            @Parameter(description = "机构 ID") @RequestParam(required = false) String orgId) {
        return R.ok(roleService.list(new Page<>(pageNo, pageSize), roleName, roleCode, orgId));
    }

    @Operation(summary = "可用角色列表", description = "返回指定机构下可用角色（不分页）")
    @GetMapping("/usable/list")
    public R<?> usableList(
            @Parameter(description = "机构 ID") @RequestParam(required = false) String orgId) {
        return R.ok(roleService.usableList(orgId));
    }

    @Operation(summary = "按 ID 查询角色", description = "返回角色详情")
    @GetMapping("/queryById")
    public R<?> queryById(
            @Parameter(description = "角色 ID") @RequestParam String id) {
        return R.ok(roleService.getById(id));
    }

    @Operation(summary = "查询全部角色", description = "返回全部角色列表")
    @GetMapping("/queryall")
    public R<?> queryAll() {
        return R.ok(roleService.queryAll());
    }

    @Operation(summary = "校验角色编码", description = "检查角色编码在机构下是否唯一")
    @GetMapping("/checkRoleCode")
    public R<?> checkRoleCode(
            @Parameter(description = "角色编码") @RequestParam String roleCode,
            @Parameter(description = "机构 ID") @RequestParam(required = false) String orgId,
            @Parameter(description = "编辑时排除的角色 ID") @RequestParam(required = false) String id) {
        return R.ok(roleService.checkRoleCode(roleCode, orgId, id));
    }

    @Operation(summary = "新增角色", description = "创建系统角色")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "角色实体")
    @PostMapping("/add")
    public R<?> add(@RequestBody SysRole role) {
        roleService.add(role);
        return R.ok("添加成功", null);
    }

    @Operation(summary = "编辑角色", description = "更新角色信息")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "角色实体（含 id）")
    @PutMapping("/edit")
    public R<?> edit(@RequestBody SysRole role) {
        roleService.edit(role);
        return R.ok("编辑成功", null);
    }

    @Operation(summary = "删除角色", description = "逻辑删除角色")
    @DeleteMapping("/delete")
    public R<?> delete(
            @Parameter(description = "角色 ID") @RequestParam String id) {
        roleService.delete(id);
        return R.ok("删除成功", null);
    }

    @Operation(summary = "批量删除角色", description = "按逗号分隔 ID 批量删除")
    @DeleteMapping("/deleteBatch")
    public R<?> deleteBatch(
            @Parameter(description = "角色 ID，多个用逗号分隔") @RequestParam String ids) {
        roleService.deleteBatch(Arrays.asList(ids.split(",")));
        return R.ok("批量删除成功", null);
    }

    @Operation(summary = "角色权限树", description = "返回用于角色授权的权限树结构")
    @GetMapping("/queryTreeList")
    public R<?> queryTreeList() {
        return R.ok(roleService.queryTreeList());
    }

    @Operation(summary = "查询角色数据规则", description = "获取某权限在角色上已配置的数据规则")
    @GetMapping("/datarule/{permissionId}/{roleId}")
    public R<?> getDataRule(
            @Parameter(description = "权限 ID") @PathVariable String permissionId,
            @Parameter(description = "角色 ID") @PathVariable String roleId) {
        return R.ok(roleService.getDataRule(permissionId, roleId));
    }

    @Operation(summary = "保存角色数据规则", description = "为角色绑定权限的数据规则 ID 列表")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "含 permissionId、roleId、dataRuleIds")
    @PostMapping("/datarule")
    public R<?> saveDataRule(@RequestBody Map<String, String> body) {
        roleService.saveDataRule(body.get("permissionId"), body.get("roleId"), body.get("dataRuleIds"));
        return R.ok("保存成功", null);
    }
}
