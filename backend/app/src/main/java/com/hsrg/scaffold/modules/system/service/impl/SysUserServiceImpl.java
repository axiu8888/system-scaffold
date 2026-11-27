package com.hsrg.scaffold.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hsrg.scaffold.common.exception.BizException;
import com.hsrg.scaffold.common.utils.IdUtils;
import com.hsrg.scaffold.common.utils.SecurityUtils;
import com.hsrg.scaffold.modules.recycle.service.RecycleService;
import com.hsrg.scaffold.modules.system.entity.SysUser;
import com.hsrg.scaffold.modules.system.entity.SysUserOrg;
import com.hsrg.scaffold.modules.system.entity.SysUserRole;
import com.hsrg.scaffold.modules.system.mapper.SysUserMapper;
import com.hsrg.scaffold.modules.system.mapper.SysUserOrgMapper;
import com.hsrg.scaffold.modules.system.mapper.SysUserRoleMapper;
import com.hsrg.scaffold.modules.system.service.SysUserService;
import com.hsrg.scaffold.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final SysUserRoleMapper userRoleMapper;
    private final SysUserOrgMapper userOrgMapper;
    private final PasswordEncoder passwordEncoder;
    private final RecycleService recycleService;

    @Override
    public IPage<SysUser> queryPage(Page<SysUser> page, String username, String realname, String orgId) {
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        qw.like(StringUtils.hasText(username), SysUser::getUsername, username)
                .like(StringUtils.hasText(realname), SysUser::getRealname, realname);

        String filterOrgId = orgId;
        if (!SecurityUtils.isSuperAdmin()) {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            filterOrgId = loginUser != null ? loginUser.getOrgId() : null;
            if (!StringUtils.hasText(filterOrgId)) {
                return page;
            }
        }
        if (StringUtils.hasText(filterOrgId)) {
            List<SysUserOrg> relations = userOrgMapper.selectList(new LambdaQueryWrapper<SysUserOrg>()
                    .eq(SysUserOrg::getOrgId, filterOrgId));
            List<String> userIds = relations.stream().map(SysUserOrg::getUserId).distinct().collect(Collectors.toList());
            if (userIds.isEmpty()) {
                return page;
            }
            qw.in(SysUser::getId, userIds);
        }
        qw.orderByDesc(SysUser::getCreateTime);
        IPage<SysUser> result = this.page(page, qw);
        result.getRecords().forEach(u -> u.setPassword(null));
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addUser(SysUser user) {
        if (!StringUtils.hasText(user.getUsername())) {
            throw new BizException("用户名不能为空");
        }
        if (checkOnlyUser(user.getUsername())) {
            throw new BizException("用户名已存在");
        }
        if (!StringUtils.hasText(user.getPassword())) {
            user.setPassword("123456");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        user.setFailTimes(0);
        this.save(user);
        bindRoles(user.getId(), firstNonBlank(user.getRoleIds(), user.getSelectedroles()));
        bindOrgs(user.getId(), firstNonBlank(user.getOrgIds(), user.getSelecteddeparts()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editUser(SysUser user) {
        if (!StringUtils.hasText(user.getId())) {
            throw new BizException("用户ID不能为空");
        }
        SysUser db = this.getById(user.getId());
        if (db == null) {
            throw new BizException("用户不存在");
        }
        user.setPassword(null);
        user.setFailTimes(null);
        this.updateById(user);
        if (user.getRoleIds() != null || user.getSelectedroles() != null) {
            userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, user.getId()));
            bindRoles(user.getId(), firstNonBlank(user.getRoleIds(), user.getSelectedroles()));
        }
        if (user.getOrgIds() != null || user.getSelecteddeparts() != null) {
            userOrgMapper.delete(new LambdaQueryWrapper<SysUserOrg>().eq(SysUserOrg::getUserId, user.getId()));
            bindOrgs(user.getId(), firstNonBlank(user.getOrgIds(), user.getSelecteddeparts()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(String id) {
        SysUser user = this.getById(id);
        if (user == null) {
            return;
        }
        this.removeById(id);
        recycleService.moveToRecycle("sys_user", id, user.getUsername(), user.getOrgId(), null, user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(String ids) {
        if (!StringUtils.hasText(ids)) {
            return;
        }
        for (String id : ids.split(",")) {
            if (StringUtils.hasText(id)) {
                deleteUser(id.trim());
            }
        }
    }

    @Override
    public void frozenBatch(Integer status, String ids) {
        if (!StringUtils.hasText(ids) || status == null) {
            throw new BizException("参数不完整");
        }
        for (String id : ids.split(",")) {
            if (!StringUtils.hasText(id)) {
                continue;
            }
            SysUser u = new SysUser();
            u.setId(id.trim());
            u.setStatus(status);
            this.updateById(u);
        }
    }

    @Override
    public void changePassword(String id, String password) {
        if (!StringUtils.hasText(id) || !StringUtils.hasText(password)) {
            throw new BizException("参数不完整");
        }
        SysUser u = new SysUser();
        u.setId(id);
        u.setPassword(passwordEncoder.encode(password));
        u.setFailTimes(0);
        this.updateById(u);
    }

    @Override
    public void updatePassword(String oldPassword, String password) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            throw new BizException("未登录");
        }
        SysUser user = this.getById(loginUser.getUserId());
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BizException("原密码错误");
        }
        changePassword(user.getId(), password);
    }

    @Override
    public boolean checkOnlyUser(String username) {
        if (!StringUtils.hasText(username)) {
            return false;
        }
        return this.count(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)) > 0;
    }

    @Override
    public List<String> queryUserRole(String userid) {
        return userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userid))
                .stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
    }

    @Override
    public List<SysUserOrg> userOrgList(String userId) {
        return userOrgMapper.selectList(new LambdaQueryWrapper<SysUserOrg>()
                .eq(SysUserOrg::getUserId, userId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addUserRole(String roleId, List<String> userIdList) {
        if (!StringUtils.hasText(roleId) || userIdList == null) {
            return;
        }
        for (String userId : userIdList) {
            Long cnt = userRoleMapper.selectCount(new LambdaQueryWrapper<SysUserRole>()
                    .eq(SysUserRole::getRoleId, roleId)
                    .eq(SysUserRole::getUserId, userId));
            if (cnt != null && cnt > 0) {
                continue;
            }
            SysUserRole ur = new SysUserRole();
            ur.setId(IdUtils.simpleUuid());
            ur.setRoleId(roleId);
            ur.setUserId(userId);
            userRoleMapper.insert(ur);
        }
    }

    @Override
    public void deleteUserRole(String roleId, String userId) {
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>()
                .eq(StringUtils.hasText(roleId), SysUserRole::getRoleId, roleId)
                .eq(StringUtils.hasText(userId), SysUserRole::getUserId, userId));
    }

    @Override
    public List<SysUser> orgUserList(String orgId) {
        List<SysUserOrg> relations = userOrgMapper.selectList(new LambdaQueryWrapper<SysUserOrg>()
                .eq(SysUserOrg::getOrgId, orgId));
        if (relations.isEmpty()) {
            return List.of();
        }
        List<String> userIds = relations.stream().map(SysUserOrg::getUserId).collect(Collectors.toList());
        List<SysUser> users = this.listByIds(userIds);
        users.forEach(u -> u.setPassword(null));
        return users;
    }

    private void bindRoles(String userId, String roleIds) {
        if (!StringUtils.hasText(roleIds)) {
            return;
        }
        Arrays.stream(roleIds.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .forEach(roleId -> {
                    SysUserRole ur = new SysUserRole();
                    ur.setId(IdUtils.simpleUuid());
                    ur.setUserId(userId);
                    ur.setRoleId(roleId);
                    userRoleMapper.insert(ur);
                });
    }

    private void bindOrgs(String userId, String orgIds) {
        if (!StringUtils.hasText(orgIds)) {
            return;
        }
        String[] arr = Arrays.stream(orgIds.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toArray(String[]::new);
        for (int i = 0; i < arr.length; i++) {
            SysUserOrg uo = new SysUserOrg();
            uo.setId(IdUtils.simpleUuid());
            uo.setUserId(userId);
            uo.setOrgId(arr[i]);
            uo.setActive(i == 0 ? 1 : 0);
            userOrgMapper.insert(uo);
        }
        if (arr.length > 0) {
            SysUser patch = new SysUser();
            patch.setId(userId);
            patch.setOrgId(arr[0]);
            this.updateById(patch);
        }
    }

    private String firstNonBlank(String a, String b) {
        if (StringUtils.hasText(a)) {
            return a;
        }
        return b;
    }
}
