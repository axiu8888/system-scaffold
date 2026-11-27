package com.hsrg.scaffold.modules.system.controller;

import com.hsrg.spring.aop.web.AopWebPointCut;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.scaffold.common.result.R;
import com.hsrg.scaffold.modules.system.entity.SysUser;
import com.hsrg.scaffold.modules.system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Map;

@Tag(name = "用户管理", description = "系统用户的增删改查、冻结、密码、角色与机构关联")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/sys/user")
@RequiredArgsConstructor
public class SysUserController {

    private final UserService userService;

    @Operation(summary = "分页查询用户", description = "按关键字、机构筛选用户列表")
    @GetMapping("/list")
    public R<?> list(
            @Parameter(description = "页码，从 1 开始") @RequestParam(defaultValue = "1") long pageNo,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") long pageSize,
            @Parameter(description = "关键字（用户名/姓名等）") @RequestParam(required = false) String keyword,
            @Parameter(description = "机构 ID") @RequestParam(required = false) String orgId) {
        return R.ok(userService.listByKeyword(new Page<>(pageNo, pageSize), keyword, orgId));
    }

    @Operation(summary = "按 ID 查询用户", description = "返回用户详情")
    @GetMapping("/queryById")
    public R<?> queryById(
            @Parameter(description = "用户 ID") @RequestParam String id) {
        return R.ok(userService.getById(id));
    }

    @Operation(summary = "新增用户", description = "请求体含用户字段及 roleIds/orgIds（或 selectedroles/selecteddeparts）")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "用户信息及角色、机构 ID 列表")
    @PostMapping("/add")
    public R<?> add(@RequestBody Map<String, Object> body) {
        SysUser user = mapUser(body);
        String roleIds = body.get("roleIds") != null ? str(body.get("roleIds")) : str(body.get("selectedroles"));
        String orgIds = body.get("orgIds") != null ? str(body.get("orgIds")) : str(body.get("selecteddeparts"));
        userService.add(user, roleIds, orgIds);
        return R.ok("添加成功", null);
    }

    @Operation(summary = "编辑用户", description = "按 ID 更新用户及其角色、机构关联")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "用户信息及角色、机构 ID 列表")
    @PutMapping("/edit")
    public R<?> edit(@RequestBody Map<String, Object> body) {
        SysUser user = mapUser(body);
        String roleIds = body.containsKey("roleIds") ? str(body.get("roleIds")) : str(body.get("selectedroles"));
        String orgIds = body.containsKey("orgIds") ? str(body.get("orgIds")) : str(body.get("selecteddeparts"));
        userService.edit(user, roleIds, orgIds);
        return R.ok("编辑成功", null);
    }

    @Operation(summary = "删除用户", description = "逻辑删除指定用户")
    @DeleteMapping("/delete")
    public R<?> delete(
            @Parameter(description = "用户 ID") @RequestParam String id) {
        userService.delete(id);
        return R.ok("删除成功", null);
    }

    @Operation(summary = "批量删除用户", description = "按逗号分隔的 ID 列表批量逻辑删除")
    @DeleteMapping("/deleteBatch")
    public R<?> deleteBatch(
            @Parameter(description = "用户 ID，多个用逗号分隔") @RequestParam String ids) {
        userService.deleteBatch(Arrays.asList(ids.split(",")));
        return R.ok("批量删除成功", null);
    }

    @Operation(summary = "批量冻结/解冻", description = "批量修改用户状态：1 正常，2 冻结")
    @PutMapping("/frozenBatch")
    public R<?> frozenBatch(
            @Parameter(description = "用户 ID，多个用逗号分隔") @RequestParam String ids,
            @Parameter(description = "目标状态：1 正常，2 冻结") @RequestParam Integer status) {
        userService.frozenBatch(ids, status);
        return R.ok("操作成功", null);
    }

    @Operation(summary = "管理员修改密码", description = "按 userId/id 重置指定用户密码")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "含 userId（或 id）与 password")
    @PutMapping("/changePassword")
    public R<?> changePassword(@RequestBody Map<String, String> body) {
        userService.changePassword(body.get("userId") != null ? body.get("userId") : body.get("id"),
                body.get("password"));
        return R.ok("密码修改成功", null);
    }

    @Operation(summary = "修改当前用户密码", description = "需提供旧密码与新密码")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "含 oldPassword 与 password/newPassword")
    @PutMapping("/updatePassword")
    public R<?> updatePassword(@RequestBody Map<String, String> body) {
        userService.updatePassword(body.get("oldPassword"), body.get("password") != null
                ? body.get("password") : body.get("newPassword"));
        return R.ok("密码修改成功", null);
    }

    @Operation(summary = "校验用户名唯一", description = "检查用户名是否已被占用；编辑时可排除自身 id")
    @GetMapping("/checkOnlyUser")
    public R<?> checkOnlyUser(
            @Parameter(description = "待校验用户名") @RequestParam String username,
            @Parameter(description = "编辑时排除的用户 ID") @RequestParam(required = false) String id) {
        return R.ok(userService.checkOnlyUser(username, id));
    }

    @Operation(summary = "查询用户角色", description = "返回用户已分配的角色 ID 列表")
    @GetMapping("/queryUserRole")
    public R<?> queryUserRole(
            @Parameter(description = "用户 ID") @RequestParam String userid) {
        return R.ok(userService.queryUserRole(userid));
    }

    @Operation(summary = "查询用户所属机构", description = "返回用户关联的机构列表")
    @GetMapping("/userOrgList")
    public R<?> userOrgList(
            @Parameter(description = "用户 ID") @RequestParam String userId) {
        return R.ok(userService.userOrgList(userId));
    }

    @Operation(summary = "为用户添加角色", description = "建立用户与角色的关联")
    @PostMapping("/addUserRole")
    public R<?> addUserRole(
            @Parameter(description = "用户 ID") @RequestParam String userId,
            @Parameter(description = "角色 ID") @RequestParam String roleId) {
        userService.addUserRole(userId, roleId);
        return R.ok("添加成功", null);
    }

    @Operation(summary = "移除用户角色", description = "删除用户与指定角色的关联")
    @DeleteMapping("/deleteUserRole")
    public R<?> deleteUserRole(
            @Parameter(description = "用户 ID") @RequestParam String userId,
            @Parameter(description = "角色 ID") @RequestParam String roleId) {
        userService.deleteUserRole(userId, roleId);
        return R.ok("删除成功", null);
    }

    @Operation(summary = "批量移除角色下用户", description = "从指定角色中批量移除多个用户")
    @DeleteMapping("/deleteUserRoleBatch")
    public R<?> deleteUserRoleBatch(
            @Parameter(description = "用户 ID，多个用逗号分隔") @RequestParam String userIds,
            @Parameter(description = "角色 ID") @RequestParam String roleId) {
        userService.deleteUserRoleBatch(userIds, roleId);
        return R.ok("删除成功", null);
    }

    @Operation(summary = "分页查询角色下用户", description = "查询已分配给某角色的用户列表")
    @GetMapping("/userRoleList")
    public R<?> userRoleList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") long pageNo,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") long pageSize,
            @Parameter(description = "角色 ID") @RequestParam String roleId) {
        return R.ok(userService.userRoleList(new Page<>(pageNo, pageSize), roleId));
    }

    @Operation(summary = "保存用户机构关联", description = "覆盖设置用户所属机构列表")
    @PostMapping("/editUserOrg")
    public R<?> editUserOrg(
            @Parameter(description = "用户 ID") @RequestParam String userId,
            @Parameter(description = "机构 ID，多个用逗号分隔") @RequestParam String orgIds) {
        userService.editUserOrg(userId, orgIds);
        return R.ok("保存成功", null);
    }

    @Operation(summary = "从机构移除用户", description = "解除用户与指定机构的关联")
    @DeleteMapping("/deleteUserInOrg")
    public R<?> deleteUserInOrg(
            @Parameter(description = "用户 ID") @RequestParam String userId,
            @Parameter(description = "机构 ID") @RequestParam String orgId) {
        userService.deleteUserInOrg(userId, orgId);
        return R.ok("移除成功", null);
    }

    @Operation(summary = "分页查询机构下用户", description = "查询某机构内的用户列表")
    @GetMapping("/orgUserList")
    public R<?> orgUserList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") long pageNo,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") long pageSize,
            @Parameter(description = "机构 ID") @RequestParam String orgId) {
        return R.ok(userService.orgUserList(new Page<>(pageNo, pageSize), orgId));
    }

    private SysUser mapUser(Map<String, Object> body) {
        SysUser user = new SysUser();
        if (body.get("id") != null) {
            user.setId(String.valueOf(body.get("id")));
        }
        if (body.get("username") != null) {
            user.setUsername(String.valueOf(body.get("username")));
        }
        if (body.get("realname") != null) {
            user.setRealname(String.valueOf(body.get("realname")));
        }
        if (body.get("password") != null) {
            user.setPassword(String.valueOf(body.get("password")));
        }
        if (body.get("avatar") != null) {
            user.setAvatar(String.valueOf(body.get("avatar")));
        }
        if (body.get("email") != null) {
            user.setEmail(String.valueOf(body.get("email")));
        }
        if (body.get("phone") != null) {
            user.setPhone(String.valueOf(body.get("phone")));
        }
        if (body.get("orgId") != null) {
            user.setOrgId(String.valueOf(body.get("orgId")));
        }
        if (body.get("sex") != null) {
            user.setSex(Integer.valueOf(String.valueOf(body.get("sex"))));
        }
        if (body.get("birthday") != null && !String.valueOf(body.get("birthday")).isBlank()) {
            user.setBirthday(java.time.LocalDate.parse(String.valueOf(body.get("birthday")).substring(0, 10)));
        }
        if (body.get("status") != null) {
            user.setStatus(Integer.valueOf(String.valueOf(body.get("status"))));
        }
        if (body.get("userType") != null) {
            user.setUserType(String.valueOf(body.get("userType")));
        }
        if (body.get("workNo") != null) {
            user.setWorkNo(String.valueOf(body.get("workNo")));
        }
        if (body.get("post") != null) {
            user.setPost(String.valueOf(body.get("post")));
        }
        if (body.get("userIdentity") != null && !String.valueOf(body.get("userIdentity")).isBlank()) {
            user.setUserIdentity(Integer.valueOf(String.valueOf(body.get("userIdentity"))));
        }
        return user;
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}
