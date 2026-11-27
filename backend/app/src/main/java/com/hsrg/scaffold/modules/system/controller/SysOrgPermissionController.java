package com.hsrg.scaffold.modules.system.controller;

import com.hsrg.spring.aop.web.AopWebPointCut;
import com.hsrg.scaffold.common.result.R;
import com.hsrg.scaffold.modules.system.service.OrgRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "机构权限", description = "机构权限数据规则、机构角色授权与可选权限树")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/sys/orgPermission")
@RequiredArgsConstructor
public class SysOrgPermissionController {

    private final OrgRoleService orgRoleService;

    @Operation(summary = "查询机构权限数据规则", description = "获取某权限在机构上的数据规则")
    @GetMapping("/datarule/{permissionId}/{orgId}")
    public R<?> getDataRule(
            @Parameter(description = "权限 ID") @PathVariable String permissionId,
            @Parameter(description = "机构 ID") @PathVariable String orgId) {
        return R.ok(orgRoleService.getOrgPermissionDataRule(permissionId, orgId));
    }

    @Operation(summary = "保存机构权限数据规则", description = "为机构绑定权限数据规则 ID")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "含 permissionId、orgId、dataRuleIds")
    @PostMapping("/datarule")
    public R<?> saveDataRule(@RequestBody Map<String, String> body) {
        orgRoleService.saveOrgPermissionDataRule(body.get("permissionId"), body.get("orgId"),
                body.get("dataRuleIds"));
        return R.ok("保存成功", null);
    }

    @Operation(summary = "查询机构角色已授权限", description = "返回机构角色已分配的权限 ID")
    @GetMapping("/queryOrgRolePermission")
    public R<?> queryOrgRolePermission(
            @Parameter(description = "机构角色 ID") @RequestParam String orgRoleId) {
        return R.ok(orgRoleService.queryOrgRolePermission(orgRoleId));
    }

    @Operation(summary = "保存机构角色权限", description = "为机构角色分配菜单权限")
    @PostMapping("/saveOrgRolePermission")
    public R<?> saveOrgRolePermission(
            @Parameter(description = "机构 ID") @RequestParam String orgId,
            @Parameter(description = "机构角色 ID") @RequestParam String orgRoleId,
            @Parameter(description = "权限 ID，多个用逗号分隔") @RequestParam(required = false) String permissionIds) {
        orgRoleService.saveOrgRolePermission(orgId, orgRoleId, permissionIds);
        return R.ok("保存成功", null);
    }

    @Operation(summary = "机构角色可选权限树", description = "返回机构可用于角色授权的权限树")
    @GetMapping("/queryTreeListForOrgRole")
    public R<?> queryTreeListForOrgRole(
            @Parameter(description = "机构 ID") @RequestParam String orgId) {
        return R.ok(orgRoleService.queryTreeListForOrgRole(orgId));
    }
}
