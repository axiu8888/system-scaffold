package com.hsrg.scaffold.modules.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hsrg.scaffold.modules.system.entity.SysOrgRole;
import com.hsrg.scaffold.modules.system.entity.SysPermission;

import java.util.List;

public interface SysOrgRoleService extends IService<SysOrgRole> {

    IPage<SysOrgRole> queryPage(Page<SysOrgRole> page, String orgId, String roleName);

    void addOrgRole(SysOrgRole role);

    void editOrgRole(SysOrgRole role);

    void deleteOrgRole(String id);

    void deleteBatch(String ids);

    List<String> queryOrgRolePermission(String orgRoleId);

    void saveOrgRolePermission(String orgId, String orgRoleId, String permissionIds, String lastPermissionIds);

    void orgRoleUserAdd(String orgRoleId, List<String> userIdList);

    void orgRoleUserDelete(String orgRoleId, String userId);

    List<SysOrgRole> getOrgRoleByUserId(String userId);

    List<SysPermission> queryTreeListForOrgRole(String orgId);
}
