package com.hsrg.scaffold.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hsrg.scaffold.common.exception.BizException;
import com.hsrg.scaffold.common.utils.SecurityUtils;
import com.hsrg.scaffold.modules.recycle.service.RecycleService;
import com.hsrg.scaffold.modules.system.entity.SysRole;
import com.hsrg.scaffold.modules.system.entity.SysRolePermission;
import com.hsrg.scaffold.modules.system.entity.SysUserRole;
import com.hsrg.scaffold.modules.system.mapper.SysRoleMapper;
import com.hsrg.scaffold.modules.system.mapper.SysRolePermissionMapper;
import com.hsrg.scaffold.modules.system.mapper.SysUserRoleMapper;
import com.hsrg.scaffold.modules.system.service.SysRoleService;
import com.hsrg.scaffold.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    private final RecycleService recycleService;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRolePermissionMapper rolePermissionMapper;

    @Override
    public IPage<SysRole> queryPage(Page<SysRole> page, String roleName, String roleCode) {
        LambdaQueryWrapper<SysRole> qw = new LambdaQueryWrapper<>();
        qw.like(StringUtils.hasText(roleName), SysRole::getRoleName, roleName)
                .like(StringUtils.hasText(roleCode), SysRole::getRoleCode, roleCode);
        if (!SecurityUtils.isSuperAdmin()) {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            String orgId = loginUser != null ? loginUser.getOrgId() : null;
            qw.and(w -> w.isNull(SysRole::getOrgId)
                    .or()
                    .eq(StringUtils.hasText(orgId), SysRole::getOrgId, orgId));
        }
        qw.orderByDesc(SysRole::getCreateTime);
        return this.page(page, qw);
    }

    @Override
    public void addRole(SysRole role) {
        if (!StringUtils.hasText(role.getRoleCode())) {
            throw new BizException("角色编码不能为空");
        }
        if (checkRoleCode(role.getRoleCode(), null)) {
            throw new BizException("角色编码已存在");
        }
        if (role.getScopeType() == null) {
            role.setScopeType(1);
        }
        this.save(role);
    }

    @Override
    public void editRole(SysRole role) {
        if (!StringUtils.hasText(role.getId())) {
            throw new BizException("角色ID不能为空");
        }
        if (StringUtils.hasText(role.getRoleCode()) && checkRoleCode(role.getRoleCode(), role.getId())) {
            throw new BizException("角色编码已存在");
        }
        this.updateById(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(String id) {
        SysRole role = this.getById(id);
        if (role == null) {
            return;
        }
        this.removeById(id);
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getRoleId, id));
        rolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>().eq(SysRolePermission::getRoleId, id));
        recycleService.moveToRecycle("sys_role", id, role.getRoleName(), role.getOrgId(), null, role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(String ids) {
        if (!StringUtils.hasText(ids)) {
            return;
        }
        for (String id : ids.split(",")) {
            if (StringUtils.hasText(id)) {
                deleteRole(id.trim());
            }
        }
    }

    @Override
    public SysRole queryById(String id) {
        return this.getById(id);
    }

    @Override
    public List<SysRole> queryAll() {
        LambdaQueryWrapper<SysRole> qw = new LambdaQueryWrapper<>();
        if (!SecurityUtils.isSuperAdmin()) {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            String orgId = loginUser != null ? loginUser.getOrgId() : null;
            qw.and(w -> w.isNull(SysRole::getOrgId)
                    .or()
                    .eq(StringUtils.hasText(orgId), SysRole::getOrgId, orgId));
        }
        return this.list(qw);
    }

    @Override
    public boolean checkRoleCode(String roleCode, String id) {
        LambdaQueryWrapper<SysRole> qw = new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, roleCode)
                .ne(StringUtils.hasText(id), SysRole::getId, id);
        return this.count(qw) > 0;
    }

    @Override
    public List<SysRole> usableList() {
        return queryAll();
    }
}
