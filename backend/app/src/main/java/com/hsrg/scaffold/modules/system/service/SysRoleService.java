package com.hsrg.scaffold.modules.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hsrg.scaffold.modules.system.entity.SysRole;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {

    IPage<SysRole> queryPage(Page<SysRole> page, String roleName, String roleCode);

    void addRole(SysRole role);

    void editRole(SysRole role);

    void deleteRole(String id);

    void deleteBatch(String ids);

    SysRole queryById(String id);

    List<SysRole> queryAll();

    boolean checkRoleCode(String roleCode, String id);

    List<SysRole> usableList();
}
