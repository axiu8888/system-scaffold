package com.hsrg.scaffold.modules.system.controller;

import com.hsrg.spring.aop.web.AopWebPointCut;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.scaffold.common.result.R;
import com.hsrg.scaffold.modules.system.entity.SysOrgRole;
import com.hsrg.scaffold.modules.system.service.OrgRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Map;

@Tag(name = "机构角色", description = "机构内角色管理、用户分配与数据规则")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/sys/orgRole")
@RequiredArgsConstructor
public class SysOrgRoleController {

    private final OrgRoleService orgRoleService;

    @Operation(summary = "分页查询机构角色", description = "按机构、角色名筛选")
    @GetMapping("/list")
    public R<?> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") long pageNo,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") long pageSize,
            @Parameter(description = "机构 ID") @RequestParam(required = false) String orgId,
            @Parameter(description = "角色名称") @RequestParam(required = false) String roleName) {
        return R.ok(orgRoleService.list(new Page<>(pageNo, pageSize), orgId, roleName));
    }

    @Operation(summary = "按 ID 查询机构角色", description = "返回机构角色详情")
    @GetMapping("/queryById")
    public R<?> queryById(
            @Parameter(description = "机构角色 ID") @RequestParam String id) {
        return R.ok(orgRoleService.getById(id));
    }

    @Operation(summary = "机构下角色列表", description = "返回指定机构的全部机构角色")
    @GetMapping("/getOrgRoleList")
    public R<?> getOrgRoleList(
            @Parameter(description = "机构 ID") @RequestParam String orgId) {
        return R.ok(orgRoleService.getOrgRoleList(orgId));
    }

    @Operation(summary = "新增机构角色", description = "在机构下创建角色")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "机构角色实体")
    @PostMapping("/add")
    public R<?> add(@RequestBody SysOrgRole orgRole) {
        orgRoleService.add(orgRole);
        return R.ok("添加成功", null);
    }

    @Operation(summary = "编辑机构角色", description = "更新机构角色信息")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "机构角色实体（含 id）")
    @PutMapping("/edit")
    public R<?> edit(@RequestBody SysOrgRole orgRole) {
        orgRoleService.edit(orgRole);
        return R.ok("编辑成功", null);
    }

    @Operation(summary = "删除机构角色", description = "删除指定机构角色")
    @DeleteMapping("/delete")
    public R<?> delete(
            @Parameter(description = "机构角色 ID") @RequestParam String id) {
        orgRoleService.delete(id);
        return R.ok("删除成功", null);
    }

    @Operation(summary = "批量删除机构角色", description = "按逗号分隔 ID 批量删除")
    @DeleteMapping("/deleteBatch")
    public R<?> deleteBatch(
            @Parameter(description = "机构角色 ID，多个用逗号分隔") @RequestParam String ids) {
        orgRoleService.deleteBatch(Arrays.asList(ids.split(",")));
        return R.ok("批量删除成功", null);
    }

    @Operation(summary = "分配用户到机构角色", description = "将多个用户加入机构角色")
    @PostMapping("/orgRoleUserAdd")
    public R<?> orgRoleUserAdd(
            @Parameter(description = "机构角色 ID") @RequestParam String orgRoleId,
            @Parameter(description = "用户 ID，多个用逗号分隔") @RequestParam String userIds) {
        orgRoleService.orgRoleUserAdd(orgRoleId, userIds);
        return R.ok("分配成功", null);
    }

    @Operation(summary = "查询用户的机构角色", description = "按用户（及可选机构）查询已分配机构角色")
    @GetMapping("/getOrgRoleByUserId")
    public R<?> getOrgRoleByUserId(
            @Parameter(description = "用户 ID") @RequestParam String userId,
            @Parameter(description = "机构 ID") @RequestParam(required = false) String orgId) {
        return R.ok(orgRoleService.getOrgRoleByUserId(userId, orgId));
    }

    @Operation(summary = "查询机构角色数据规则", description = "获取权限在机构角色上的数据规则配置")
    @GetMapping("/datarule/{permissionId}/{orgId}/{orgRoleId}")
    public R<?> getDataRule(
            @Parameter(description = "权限 ID") @PathVariable String permissionId,
            @Parameter(description = "机构 ID") @PathVariable String orgId,
            @Parameter(description = "机构角色 ID") @PathVariable String orgRoleId) {
        return R.ok(orgRoleService.getOrgRoleDataRule(permissionId, orgId, orgRoleId));
    }

    @Operation(summary = "保存机构角色数据规则", description = "为机构角色绑定权限数据规则")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "含 permissionId、orgId、orgRoleId、dataRuleIds")
    @PostMapping("/datarule")
    public R<?> saveDataRule(@RequestBody Map<String, String> body) {
        orgRoleService.saveOrgRoleDataRule(body.get("permissionId"), body.get("orgId"),
                body.get("orgRoleId"), body.get("dataRuleIds"));
        return R.ok("保存成功", null);
    }
}
