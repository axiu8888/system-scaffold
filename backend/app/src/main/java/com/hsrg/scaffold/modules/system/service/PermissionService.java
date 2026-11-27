package com.hsrg.scaffold.modules.system.service;

import com.hsrg.scaffold.modules.system.entity.SysPermission;
import com.hsrg.scaffold.modules.system.entity.SysPermissionDataRule;

import java.util.List;
import java.util.Map;

public interface PermissionService {

    Map<String, Object> getUserPermissionByToken();

    List<String> getPermCode();

    List<SysPermission> listAll();

    List<SysPermission> queryTreeList();

    void add(SysPermission permission);

    void edit(SysPermission permission);

    void delete(String id);

    void deleteBatch(List<String> ids);

    List<String> queryRolePermission(String roleId, String targetApp);

    void saveRolePermission(String roleId, String permissionIds, String lastPermissionIds, String targetApp);

    List<SysPermission> appTree();

    List<SysPermissionDataRule> getPermRuleListByPermId(String permissionId);

    void addPermissionRule(SysPermissionDataRule rule);

    void editPermissionRule(SysPermissionDataRule rule);

    void deletePermissionRule(String id);

    List<SysPermissionDataRule> queryPermissionRule(String permissionId);

    List<String> queryOrgPermission(String orgId);

    void saveOrgPermission(String orgId, String permissionIds);
}
