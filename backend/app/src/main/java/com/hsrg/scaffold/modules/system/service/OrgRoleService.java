package com.hsrg.scaffold.modules.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.scaffold.modules.system.entity.SysOrgRole;
import com.hsrg.scaffold.modules.system.entity.SysPermission;

import java.util.List;
import java.util.Map;

public interface OrgRoleService {

    IPage<SysOrgRole> list(Page<SysOrgRole> page, String orgId, String roleName);

    SysOrgRole getById(String id);

    List<SysOrgRole> getOrgRoleList(String orgId);

    void add(SysOrgRole orgRole);

    void edit(SysOrgRole orgRole);

    void delete(String id);

    void deleteBatch(List<String> ids);

    void orgRoleUserAdd(String orgRoleId, String userIds);

    List<SysOrgRole> getOrgRoleByUserId(String userId, String orgId);

    List<String> queryOrgRolePermission(String orgRoleId);

    void saveOrgRolePermission(String orgId, String orgRoleId, String permissionIds);

    List<SysPermission> queryTreeListForOrgRole(String orgId);

    Map<String, Object> getOrgPermissionDataRule(String permissionId, String orgId);

    void saveOrgPermissionDataRule(String permissionId, String orgId, String dataRuleIds);

    Map<String, Object> getOrgRoleDataRule(String permissionId, String orgId, String orgRoleId);

    void saveOrgRoleDataRule(String permissionId, String orgId, String orgRoleId, String dataRuleIds);
}
