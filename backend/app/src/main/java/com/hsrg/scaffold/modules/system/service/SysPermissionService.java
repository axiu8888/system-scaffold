package com.hsrg.scaffold.modules.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hsrg.scaffold.modules.system.entity.SysPermission;
import com.hsrg.scaffold.modules.system.entity.SysPermissionDataRule;

import java.util.List;
import java.util.Map;

public interface SysPermissionService extends IService<SysPermission> {

    Map<String, Object> getUserPermissionByToken();

    List<SysPermission> queryTreeList();

    void addPermission(SysPermission permission);

    void editPermission(SysPermission permission);

    void deletePermission(String id);

    void deleteBatch(String ids);

    List<String> queryRolePermission(String roleId, String targetApp);

    void saveRolePermission(String roleId, String permissionIds, String lastPermissionIds, String targetApp);

    List<String> queryOrgPermission(String orgId);

    void saveOrgPermission(String orgId, String permissionIds, String lastPermissionIds);

    List<SysPermissionDataRule> getPermRuleListByPermId(String permissionId);

    void addPermissionRule(SysPermissionDataRule rule);

    void editPermissionRule(SysPermissionDataRule rule);

    void deletePermissionRule(String id);

    List<SysPermissionDataRule> queryPermissionRule(String permissionId);
}
