package com.hsrg.scaffold.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.scaffold.common.exception.BizException;
import com.hsrg.scaffold.common.utils.IdUtils;
import com.hsrg.scaffold.common.utils.SecurityUtils;
import com.hsrg.scaffold.modules.recycle.service.RecycleService;
import com.hsrg.scaffold.modules.system.entity.SysPermission;
import com.hsrg.scaffold.modules.system.entity.SysRole;
import com.hsrg.scaffold.modules.system.entity.SysRolePermission;
import com.hsrg.scaffold.modules.system.mapper.SysRoleMapper;
import com.hsrg.scaffold.modules.system.mapper.SysRolePermissionMapper;
import com.hsrg.scaffold.modules.system.service.PermissionService;
import com.hsrg.scaffold.modules.system.service.RoleService;
import com.hsrg.scaffold.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final SysRoleMapper roleMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final PermissionService permissionService;
    private final RecycleService recycleService;

    @Override
    public IPage<SysRole> list(Page<SysRole> page, String roleName, String roleCode, String orgId) {
        String scopeOrg = resolveOrg(orgId);
        return roleMapper.selectPage(page, new LambdaQueryWrapper<SysRole>()
                .like(StringUtils.hasText(roleName), SysRole::getRoleName, roleName)
                .like(StringUtils.hasText(roleCode), SysRole::getRoleCode, roleCode)
                .and(StringUtils.hasText(scopeOrg), w -> w.eq(SysRole::getOrgId, scopeOrg).or().isNull(SysRole::getOrgId))
                .orderByDesc(SysRole::getCreateTime));
    }

    @Override
    public List<SysRole> usableList(String orgId) {
        String scopeOrg = resolveOrg(orgId);
        return roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .and(StringUtils.hasText(scopeOrg), w -> w.eq(SysRole::getOrgId, scopeOrg).or().isNull(SysRole::getOrgId))
                .orderByAsc(SysRole::getRoleName));
    }

    @Override
    public SysRole getById(String id) {
        return roleMapper.selectById(id);
    }

    @Override
    public List<SysRole> queryAll() {
        return usableList(null);
    }

    @Override
    public boolean checkRoleCode(String roleCode, String orgId, String id) {
        Long count = roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, roleCode)
                .eq(StringUtils.hasText(orgId), SysRole::getOrgId, orgId)
                .isNull(!StringUtils.hasText(orgId), SysRole::getOrgId)
                .ne(StringUtils.hasText(id), SysRole::getId, id));
        return count == null || count == 0;
    }

    @Override
    public void add(SysRole role) {
        if (!checkRoleCode(role.getRoleCode(), role.getOrgId(), null)) {
            throw new BizException("角色编码已存在");
        }
        role.setId(IdUtils.simpleUuid());
        if (role.getScopeType() == null) {
            role.setScopeType(StringUtils.hasText(role.getOrgId()) ? 1 : 0);
        }
        if (role.getDelFlag() == null) {
            role.setDelFlag(0);
        }
        roleMapper.insert(role);
    }

    @Override
    public void edit(SysRole role) {
        if (!checkRoleCode(role.getRoleCode(), role.getOrgId(), role.getId())) {
            throw new BizException("角色编码已存在");
        }
        roleMapper.updateById(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            return;
        }
        String group = IdUtils.simpleUuid();
        recycleService.moveToRecycle("sys_role", role.getId(), role.getRoleName(), role.getOrgId(), group, role);
        List<SysRolePermission> rps = rolePermissionMapper.selectList(new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getRoleId, id));
        for (SysRolePermission rp : rps) {
            recycleService.moveToRecycle("sys_role_permission", rp.getId(), role.getRoleName(), role.getOrgId(), group, rp);
            rolePermissionMapper.deleteById(rp.getId());
        }
        roleMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<String> ids) {
        for (String id : ids) {
            delete(id);
        }
    }

    @Override
    public List<SysPermission> queryTreeList() {
        return permissionService.queryTreeList();
    }

    @Override
    public Map<String, Object> getDataRule(String permissionId, String roleId) {
        SysRolePermission rp = rolePermissionMapper.selectOne(new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getRoleId, roleId)
                .eq(SysRolePermission::getPermissionId, permissionId)
                .last("LIMIT 1"));
        Map<String, Object> map = new HashMap<>();
        map.put("datarule", permissionService.getPermRuleListByPermId(permissionId));
        map.put("drChecked", rp != null ? rp.getDataRuleIds() : null);
        return map;
    }

    @Override
    public void saveDataRule(String permissionId, String roleId, String dataRuleIds) {
        SysRolePermission rp = rolePermissionMapper.selectOne(new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getRoleId, roleId)
                .eq(SysRolePermission::getPermissionId, permissionId)
                .last("LIMIT 1"));
        if (rp == null) {
            throw new BizException("角色未授权该菜单");
        }
        rp.setDataRuleIds(dataRuleIds);
        rolePermissionMapper.updateById(rp);
    }

    private String resolveOrg(String orgId) {
        if (SecurityUtils.isSuperAdmin()) {
            return orgId;
        }
        if (StringUtils.hasText(orgId)) {
            return orgId;
        }
        LoginUser loginUser = SecurityUtils.getLoginUser();
        return loginUser != null ? loginUser.getOrgId() : null;
    }
}
