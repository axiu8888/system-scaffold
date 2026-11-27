package com.hsrg.scaffold.modules.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.scaffold.modules.system.entity.SysOrg;
import com.hsrg.scaffold.modules.system.entity.SysUser;
import com.hsrg.scaffold.security.LoginUser;

import java.util.List;
import java.util.Map;

public interface UserService {

    IPage<SysUser> list(Page<SysUser> page, String username, String realname, String orgId);

    /** 关键词匹配用户名或姓名（OR） */
    IPage<SysUser> listByKeyword(Page<SysUser> page, String keyword, String orgId);

    SysUser getById(String id);

    void add(SysUser user, String roleIds, String orgIds);

    void edit(SysUser user, String roleIds, String orgIds);

    void delete(String id);

    void deleteBatch(List<String> ids);

    void frozenBatch(String ids, Integer status);

    void changePassword(String userId, String password);

    void updatePassword(String oldPassword, String newPassword);

    boolean checkOnlyUser(String username, String id);

    List<String> queryUserRole(String userId);

    List<SysOrg> userOrgList(String userId);

    void addUserRole(String userId, String roleId);

    void deleteUserRole(String userId, String roleId);

    void deleteUserRoleBatch(String userIds, String roleId);

    IPage<SysUser> userRoleList(Page<SysUser> page, String roleId);

    void editUserOrg(String userId, String orgIds);

    void deleteUserInOrg(String userId, String orgId);

    IPage<SysUser> orgUserList(Page<SysUser> page, String orgId);

    LoginUser buildLoginUser(SysUser user, String orgId, String targetApp);

    Map<String, Object> toUserInfo(SysUser user);
}
