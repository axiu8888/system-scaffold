package com.hsrg.scaffold.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.scaffold.common.exception.BizException;
import com.hsrg.scaffold.common.utils.IdUtils;
import com.hsrg.scaffold.common.utils.SecurityUtils;
import com.hsrg.scaffold.modules.recycle.service.RecycleService;
import com.hsrg.scaffold.modules.system.entity.*;
import com.hsrg.scaffold.modules.system.mapper.*;
import com.hsrg.scaffold.modules.system.entity.SysOrg;
import com.hsrg.scaffold.modules.system.entity.SysUser;
import com.hsrg.scaffold.modules.system.entity.SysUserOrg;
import com.hsrg.scaffold.modules.system.entity.SysUserRole;
import com.hsrg.scaffold.modules.system.mapper.SysOrgMapper;
import com.hsrg.scaffold.modules.system.mapper.SysUserMapper;
import com.hsrg.scaffold.modules.system.mapper.SysUserOrgMapper;
import com.hsrg.scaffold.modules.system.mapper.SysUserRoleMapper;
import com.hsrg.scaffold.modules.system.service.UserService;
import com.hsrg.scaffold.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysUserOrgMapper userOrgMapper;
    private final SysOrgMapper orgMapper;
    private final PasswordEncoder passwordEncoder;
    private final RecycleService recycleService;

    @Override
    public IPage<SysUser> list(Page<SysUser> page, String username, String realname, String orgId) {
        String scopeOrg = resolveOrgScope(orgId);
        if (StringUtils.hasText(scopeOrg)) {
            Set<String> userIds = userOrgMapper.selectList(new LambdaQueryWrapper<SysUserOrg>()
                            .eq(SysUserOrg::getOrgId, scopeOrg))
                    .stream().map(SysUserOrg::getUserId).collect(Collectors.toSet());
            if (userIds.isEmpty()) {
                page.setRecords(List.of());
                page.setTotal(0);
                return page;
            }
            return userMapper.selectPage(page, new LambdaQueryWrapper<SysUser>()
                    .in(SysUser::getId, userIds)
                    .like(StringUtils.hasText(username), SysUser::getUsername, username)
                    .like(StringUtils.hasText(realname), SysUser::getRealname, realname)
                    .orderByDesc(SysUser::getCreateTime));
        }
        return userMapper.selectPage(page, new LambdaQueryWrapper<SysUser>()
                .like(StringUtils.hasText(username), SysUser::getUsername, username)
                .like(StringUtils.hasText(realname), SysUser::getRealname, realname)
                .orderByDesc(SysUser::getCreateTime));
    }

    @Override
    public IPage<SysUser> listByKeyword(Page<SysUser> page, String keyword, String orgId) {
        String scopeOrg = resolveOrgScope(orgId);
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(scopeOrg)) {
            Set<String> userIds = userOrgMapper.selectList(new LambdaQueryWrapper<SysUserOrg>()
                            .eq(SysUserOrg::getOrgId, scopeOrg))
                    .stream().map(SysUserOrg::getUserId).collect(Collectors.toSet());
            if (userIds.isEmpty()) {
                page.setRecords(List.of());
                page.setTotal(0);
                return page;
            }
            qw.in(SysUser::getId, userIds);
        }
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(SysUser::getUsername, keyword).or().like(SysUser::getRealname, keyword));
        }
        qw.orderByDesc(SysUser::getCreateTime);
        return userMapper.selectPage(page, qw);
    }

    @Override
    public SysUser getById(String id) {
        return userMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(SysUser user, String roleIds, String orgIds) {
        if (!checkOnlyUser(user.getUsername(), null)) {
            throw new BizException("用户名已存在");
        }
        user.setId(IdUtils.simpleUuid());
        if (!StringUtils.hasText(user.getPassword())) {
            user.setPassword("Admin@123");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        if (user.getDelFlag() == null) {
            user.setDelFlag(0);
        }
        userMapper.insert(user);
        bindRoles(user.getId(), roleIds);
        bindOrgs(user.getId(), orgIds, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void edit(SysUser user, String roleIds, String orgIds) {
        SysUser db = userMapper.selectById(user.getId());
        if (db == null) {
            throw new BizException("用户不存在");
        }
        if (StringUtils.hasText(user.getUsername()) && !checkOnlyUser(user.getUsername(), user.getId())) {
            throw new BizException("用户名已存在");
        }
        user.setPassword(null);
        userMapper.updateById(user);
        if (roleIds != null) {
            userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, user.getId()));
            bindRoles(user.getId(), roleIds);
        }
        if (orgIds != null) {
            userOrgMapper.delete(new LambdaQueryWrapper<SysUserOrg>().eq(SysUserOrg::getUserId, user.getId()));
            bindOrgs(user.getId(), orgIds, false);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            return;
        }
        if (SecurityUtils.isSuperAdmin(user.getUsername())) {
            throw new BizException("不能删除超级管理员");
        }
        String group = IdUtils.simpleUuid();
        recycleService.moveToRecycle("sys_user", user.getId(), user.getUsername(), user.getOrgId(), group, user);
        userMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<String> ids) {
        for (String id : ids) {
            delete(id);
        }
    }

    @Override
    public void frozenBatch(String ids, Integer status) {
        for (String id : ids.split(",")) {
            SysUser user = userMapper.selectById(id.trim());
            if (user == null) {
                continue;
            }
            user.setStatus(status);
            userMapper.updateById(user);
        }
    }

    @Override
    public void changePassword(String userId, String password) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        user.setPassword(passwordEncoder.encode(password));
        userMapper.updateById(user);
    }

    @Override
    public void updatePassword(String oldPassword, String newPassword) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            throw new BizException("未登录");
        }
        SysUser user = userMapper.selectById(loginUser.getUserId());
        if (user == null || !passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BizException("原密码不正确");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }

    @Override
    public boolean checkOnlyUser(String username, String id) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .ne(StringUtils.hasText(id), SysUser::getId, id));
        return count == null || count == 0;
    }

    @Override
    public List<String> queryUserRole(String userId) {
        return userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userId))
                .stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
    }

    @Override
    public List<SysOrg> userOrgList(String userId) {
        List<String> orgIds = userOrgMapper.selectList(new LambdaQueryWrapper<SysUserOrg>()
                        .eq(SysUserOrg::getUserId, userId))
                .stream().map(SysUserOrg::getOrgId).collect(Collectors.toList());
        if (orgIds.isEmpty()) {
            return List.of();
        }
        return orgMapper.selectBatchIds(orgIds);
    }

    @Override
    public void addUserRole(String userId, String roleId) {
        Long count = userRoleMapper.selectCount(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, userId)
                .eq(SysUserRole::getRoleId, roleId));
        if (count != null && count > 0) {
            return;
        }
        SysUserRole ur = new SysUserRole();
        ur.setId(IdUtils.simpleUuid());
        ur.setUserId(userId);
        ur.setRoleId(roleId);
        userRoleMapper.insert(ur);
    }

    @Override
    public void deleteUserRole(String userId, String roleId) {
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, userId)
                .eq(SysUserRole::getRoleId, roleId));
    }

    @Override
    public void deleteUserRoleBatch(String userIds, String roleId) {
        for (String userId : userIds.split(",")) {
            deleteUserRole(userId.trim(), roleId);
        }
    }

    @Override
    public IPage<SysUser> userRoleList(Page<SysUser> page, String roleId) {
        Set<String> userIds = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getRoleId, roleId))
                .stream().map(SysUserRole::getUserId).collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            page.setRecords(List.of());
            page.setTotal(0);
            return page;
        }
        return userMapper.selectPage(page, new LambdaQueryWrapper<SysUser>().in(SysUser::getId, userIds));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editUserOrg(String userId, String orgIds) {
        userOrgMapper.delete(new LambdaQueryWrapper<SysUserOrg>().eq(SysUserOrg::getUserId, userId));
        bindOrgs(userId, orgIds, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUserInOrg(String userId, String orgId) {
        userOrgMapper.delete(new LambdaQueryWrapper<SysUserOrg>()
                .eq(SysUserOrg::getUserId, userId)
                .eq(SysUserOrg::getOrgId, orgId));
        SysUser user = userMapper.selectById(userId);
        if (user != null && orgId.equals(user.getOrgId())) {
            List<SysUserOrg> left = userOrgMapper.selectList(new LambdaQueryWrapper<SysUserOrg>()
                    .eq(SysUserOrg::getUserId, userId));
            user.setOrgId(left.isEmpty() ? null : left.get(0).getOrgId());
            userMapper.updateById(user);
        }
    }

    @Override
    public IPage<SysUser> orgUserList(Page<SysUser> page, String orgId) {
        Set<String> userIds = userOrgMapper.selectList(new LambdaQueryWrapper<SysUserOrg>()
                        .eq(SysUserOrg::getOrgId, orgId))
                .stream().map(SysUserOrg::getUserId).collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            page.setRecords(List.of());
            page.setTotal(0);
            return page;
        }
        return userMapper.selectPage(page, new LambdaQueryWrapper<SysUser>().in(SysUser::getId, userIds));
    }

    @Override
    public LoginUser buildLoginUser(SysUser user, String orgId, String targetApp) {
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setRealname(user.getRealname());
        loginUser.setPassword(user.getPassword());
        loginUser.setStatus(user.getStatus());
        loginUser.setOrgId(StringUtils.hasText(orgId) ? orgId : user.getOrgId());
        loginUser.setTargetApp(StringUtils.hasText(targetApp) ? targetApp : "web_admin");
        return loginUser;
    }

    @Override
    public Map<String, Object> toUserInfo(SysUser user) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("id", user.getId());
        info.put("username", user.getUsername());
        info.put("realname", user.getRealname());
        info.put("avatar", user.getAvatar());
        info.put("orgId", user.getOrgId());
        info.put("phone", user.getPhone());
        info.put("email", user.getEmail());
        info.put("sex", user.getSex());
        info.put("status", user.getStatus());
        info.put("orgList", userOrgList(user.getId()));
        info.put("roles", queryUserRole(user.getId()));
        info.put("superAdmin", SecurityUtils.isSuperAdmin(user.getUsername()));
        return info;
    }

    private String resolveOrgScope(String orgId) {
        if (SecurityUtils.isSuperAdmin()) {
            return orgId;
        }
        LoginUser loginUser = SecurityUtils.getLoginUser();
        return loginUser != null ? loginUser.getOrgId() : orgId;
    }

    private void bindRoles(String userId, String roleIds) {
        if (!StringUtils.hasText(roleIds)) {
            return;
        }
        for (String roleId : roleIds.split(",")) {
            if (!StringUtils.hasText(roleId.trim())) {
                continue;
            }
            SysUserRole ur = new SysUserRole();
            ur.setId(IdUtils.simpleUuid());
            ur.setUserId(userId);
            ur.setRoleId(roleId.trim());
            userRoleMapper.insert(ur);
        }
    }

    private void bindOrgs(String userId, String orgIds, boolean setDefault) {
        if (!StringUtils.hasText(orgIds)) {
            return;
        }
        String[] parts = orgIds.split(",");
        for (int i = 0; i < parts.length; i++) {
            String orgId = parts[i].trim();
            if (!StringUtils.hasText(orgId)) {
                continue;
            }
            SysUserOrg uo = new SysUserOrg();
            uo.setId(IdUtils.simpleUuid());
            uo.setUserId(userId);
            uo.setOrgId(orgId);
            uo.setActive(i == 0 ? 1 : 0);
            userOrgMapper.insert(uo);
            if (setDefault && i == 0) {
                SysUser user = userMapper.selectById(userId);
                if (user != null && !StringUtils.hasText(user.getOrgId())) {
                    user.setOrgId(orgId);
                    userMapper.updateById(user);
                }
            }
        }
    }
}
