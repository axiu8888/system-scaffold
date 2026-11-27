package com.hsrg.scaffold.modules.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.scaffold.modules.system.entity.SysPermission;
import com.hsrg.scaffold.modules.system.entity.SysRole;

import java.util.List;
import java.util.Map;

public interface RoleService {

    IPage<SysRole> list(Page<SysRole> page, String roleName, String roleCode, String orgId);

    List<SysRole> usableList(String orgId);

    SysRole getById(String id);

    List<SysRole> queryAll();

    boolean checkRoleCode(String roleCode, String orgId, String id);

    void add(SysRole role);

    void edit(SysRole role);

    void delete(String id);

    void deleteBatch(List<String> ids);

    List<SysPermission> queryTreeList();

    Map<String, Object> getDataRule(String permissionId, String roleId);

    void saveDataRule(String permissionId, String roleId, String dataRuleIds);
}
