package com.hsrg.scaffold.modules.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hsrg.scaffold.modules.system.entity.SysUser;
import com.hsrg.scaffold.modules.system.entity.SysUserOrg;

import java.util.List;

public interface SysUserService extends IService<SysUser> {

    IPage<SysUser> queryPage(Page<SysUser> page, String username, String realname, String orgId);

    void addUser(SysUser user);

    void editUser(SysUser user);

    void deleteUser(String id);

    void deleteBatch(String ids);

    void frozenBatch(Integer status, String ids);

    void changePassword(String id, String password);

    void updatePassword(String oldPassword, String password);

    boolean checkOnlyUser(String username);

    List<String> queryUserRole(String userid);

    List<SysUserOrg> userOrgList(String userId);

    void addUserRole(String roleId, List<String> userIdList);

    void deleteUserRole(String roleId, String userId);

    List<SysUser> orgUserList(String orgId);
}
