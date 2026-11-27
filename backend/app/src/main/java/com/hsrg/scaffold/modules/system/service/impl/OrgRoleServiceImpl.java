package com.hsrg.scaffold.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.scaffold.common.exception.BizException;
import com.hsrg.scaffold.common.utils.IdUtils;
import com.hsrg.scaffold.modules.recycle.service.RecycleService;
import com.hsrg.scaffold.modules.system.entity.*;
import com.hsrg.scaffold.modules.system.mapper.*;
import com.hsrg.scaffold.modules.system.entity.*;
import com.hsrg.scaffold.modules.system.mapper.SysOrgPermissionMapper;
import com.hsrg.scaffold.modules.system.mapper.SysOrgRoleMapper;
import com.hsrg.scaffold.modules.system.mapper.SysOrgRolePermissionMapper;
import com.hsrg.scaffold.modules.system.mapper.SysOrgRoleUserMapper;
import com.hsrg.scaffold.modules.system.service.OrgRoleService;
import com.hsrg.scaffold.modules.system.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrgRoleServiceImpl implements OrgRoleService {

    private final SysOrgRoleMapper orgRoleMapper;
    private final SysOrgRoleUserMapper orgRoleUserMapper;
    private final SysOrgRolePermissionMapper orgRolePermissionMapper;
    private final SysOrgPermissionMapper orgPermissionMapper;
    private final PermissionService permissionService;
    private final RecycleService recycleService;

    @Override
    public IPage<SysOrgRole> list(Page<SysOrgRole> page, String orgId, String roleName) {
        return orgRoleMapper.selectPage(page, new LambdaQueryWrapper<SysOrgRole>()
                .eq(StringUtils.hasText(orgId), SysOrgRole::getOrgId, orgId)
                .like(StringUtils.hasText(roleName), SysOrgRole::getRoleName, roleName)
                .orderByDesc(SysOrgRole::getCreateTime));
    }

    @Override
    public SysOrgRole getById(String id) {
        return orgRoleMapper.selectById(id);
    }

    @Override
    public List<SysOrgRole> getOrgRoleList(String orgId) {
        return orgRoleMapper.selectList(new LambdaQueryWrapper<SysOrgRole>()
                .eq(SysOrgRole::getOrgId, orgId)
                .orderByAsc(SysOrgRole::getRoleName));
    }

    @Override
    public void add(SysOrgRole orgRole) {
        Long count = orgRoleMapper.selectCount(new LambdaQueryWrapper<SysOrgRole>()
                .eq(SysOrgRole::getOrgId, orgRole.getOrgId())
                .eq(SysOrgRole::getRoleCode, orgRole.getRoleCode()));
        if (count != null && count > 0) {
            throw new BizException("机构角色编码已存在");
        }
        orgRole.setId(IdUtils.simpleUuid());
        if (orgRole.getDelFlag() == null) {
            orgRole.setDelFlag(0);
        }
        orgRoleMapper.insert(orgRole);
    }

    @Override
    public void edit(SysOrgRole orgRole) {
        orgRoleMapper.updateById(orgRole);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String id) {
        SysOrgRole orgRole = orgRoleMapper.selectById(id);
        if (orgRole == null) {
            return;
        }
        String group = IdUtils.simpleUuid();
        List<SysOrgRolePermission> perms = orgRolePermissionMapper.selectList(
                new LambdaQueryWrapper<SysOrgRolePermission>().eq(SysOrgRolePermission::getOrgRoleId, id));
        for (SysOrgRolePermission p : perms) {
            recycleService.moveToRecycle("sys_org_role_permission", p.getId(), orgRole.getRoleName(),
                    orgRole.getOrgId(), group, p);
            orgRolePermissionMapper.deleteById(p.getId());
        }
        List<SysOrgRoleUser> users = orgRoleUserMapper.selectList(
                new LambdaQueryWrapper<SysOrgRoleUser>().eq(SysOrgRoleUser::getOrgRoleId, id));
        for (SysOrgRoleUser u : users) {
            recycleService.moveToRecycle("sys_org_role_user", u.getId(), orgRole.getRoleName(),
                    orgRole.getOrgId(), group, u);
            orgRoleUserMapper.deleteById(u.getId());
        }
        recycleService.moveToRecycle("sys_org_role", orgRole.getId(), orgRole.getRoleName(),
                orgRole.getOrgId(), group, orgRole);
        orgRoleMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<String> ids) {
        for (String id : ids) {
            delete(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void orgRoleUserAdd(String orgRoleId, String userIds) {
        if (!StringUtils.hasText(userIds)) {
            return;
        }
        for (String userId : userIds.split(",")) {
            String uid = userId.trim();
            if (!StringUtils.hasText(uid)) {
                continue;
            }
            Long count = orgRoleUserMapper.selectCount(new LambdaQueryWrapper<SysOrgRoleUser>()
                    .eq(SysOrgRoleUser::getOrgRoleId, orgRoleId)
                    .eq(SysOrgRoleUser::getUserId, uid));
            if (count != null && count > 0) {
                continue;
            }
            SysOrgRoleUser oru = new SysOrgRoleUser();
            oru.setId(IdUtils.simpleUuid());
            oru.setOrgRoleId(orgRoleId);
            oru.setUserId(uid);
            orgRoleUserMapper.insert(oru);
        }
    }

    @Override
    public List<SysOrgRole> getOrgRoleByUserId(String userId, String orgId) {
        Set<String> roleIds = orgRoleUserMapper.selectList(new LambdaQueryWrapper<SysOrgRoleUser>()
                        .eq(SysOrgRoleUser::getUserId, userId))
                .stream().map(SysOrgRoleUser::getOrgRoleId).collect(Collectors.toSet());
        if (roleIds.isEmpty()) {
            return List.of();
        }
        return orgRoleMapper.selectList(new LambdaQueryWrapper<SysOrgRole>()
                .in(SysOrgRole::getId, roleIds)
                .eq(StringUtils.hasText(orgId), SysOrgRole::getOrgId, orgId));
    }

    @Override
    public List<String> queryOrgRolePermission(String orgRoleId) {
        return orgRolePermissionMapper.selectList(new LambdaQueryWrapper<SysOrgRolePermission>()
                        .eq(SysOrgRolePermission::getOrgRoleId, orgRoleId))
                .stream().map(SysOrgRolePermission::getPermissionId).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrgRolePermission(String orgId, String orgRoleId, String permissionIds) {
        orgRolePermissionMapper.delete(new LambdaQueryWrapper<SysOrgRolePermission>()
                .eq(SysOrgRolePermission::getOrgRoleId, orgRoleId));
        if (!StringUtils.hasText(permissionIds)) {
            return;
        }
        for (String pid : permissionIds.split(",")) {
            String permissionId = pid.trim();
            if (!StringUtils.hasText(permissionId)) {
                continue;
            }
            SysOrgRolePermission orp = new SysOrgRolePermission();
            orp.setId(IdUtils.simpleUuid());
            orp.setOrgId(orgId);
            orp.setOrgRoleId(orgRoleId);
            orp.setPermissionId(permissionId);
            orgRolePermissionMapper.insert(orp);
        }
    }

    @Override
    public List<SysPermission> queryTreeListForOrgRole(String orgId) {
        Set<String> pool = orgPermissionMapper.selectList(new LambdaQueryWrapper<SysOrgPermission>()
                        .eq(SysOrgPermission::getOrgId, orgId))
                .stream().map(SysOrgPermission::getPermissionId).collect(Collectors.toSet());
        if (pool.isEmpty()) {
            return List.of();
        }
        return permissionService.queryTreeList().stream()
                .map(root -> filterTree(root, pool))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getOrgPermissionDataRule(String permissionId, String orgId) {
        SysOrgPermission op = orgPermissionMapper.selectOne(new LambdaQueryWrapper<SysOrgPermission>()
                .eq(SysOrgPermission::getOrgId, orgId)
                .eq(SysOrgPermission::getPermissionId, permissionId)
                .last("LIMIT 1"));
        Map<String, Object> map = new HashMap<>();
        map.put("datarule", permissionService.getPermRuleListByPermId(permissionId));
        map.put("drChecked", op != null ? op.getDataRuleIds() : null);
        return map;
    }

    @Override
    public void saveOrgPermissionDataRule(String permissionId, String orgId, String dataRuleIds) {
        SysOrgPermission op = orgPermissionMapper.selectOne(new LambdaQueryWrapper<SysOrgPermission>()
                .eq(SysOrgPermission::getOrgId, orgId)
                .eq(SysOrgPermission::getPermissionId, permissionId)
                .last("LIMIT 1"));
        if (op == null) {
            throw new BizException("机构未授权该菜单");
        }
        op.setDataRuleIds(dataRuleIds);
        orgPermissionMapper.updateById(op);
    }

    @Override
    public Map<String, Object> getOrgRoleDataRule(String permissionId, String orgId, String orgRoleId) {
        SysOrgRolePermission orp = orgRolePermissionMapper.selectOne(new LambdaQueryWrapper<SysOrgRolePermission>()
                .eq(SysOrgRolePermission::getOrgRoleId, orgRoleId)
                .eq(SysOrgRolePermission::getPermissionId, permissionId)
                .eq(StringUtils.hasText(orgId), SysOrgRolePermission::getOrgId, orgId)
                .last("LIMIT 1"));
        Map<String, Object> map = new HashMap<>();
        map.put("datarule", permissionService.getPermRuleListByPermId(permissionId));
        map.put("drChecked", orp != null ? orp.getDataRuleIds() : null);
        return map;
    }

    @Override
    public void saveOrgRoleDataRule(String permissionId, String orgId, String orgRoleId, String dataRuleIds) {
        SysOrgRolePermission orp = orgRolePermissionMapper.selectOne(new LambdaQueryWrapper<SysOrgRolePermission>()
                .eq(SysOrgRolePermission::getOrgRoleId, orgRoleId)
                .eq(SysOrgRolePermission::getPermissionId, permissionId)
                .last("LIMIT 1"));
        if (orp == null) {
            throw new BizException("机构角色未授权该菜单");
        }
        orp.setDataRuleIds(dataRuleIds);
        orgRolePermissionMapper.updateById(orp);
    }

    private SysPermission filterTree(SysPermission node, Set<String> pool) {
        if (node == null) {
            return null;
        }
        List<SysPermission> children = new ArrayList<>();
        if (node.getChildren() != null) {
            for (SysPermission child : node.getChildren()) {
                SysPermission filtered = filterTree(child, pool);
                if (filtered != null) {
                    children.add(filtered);
                }
            }
        }
        if (pool.contains(node.getId()) || !children.isEmpty()) {
            SysPermission copy = new SysPermission();
            copy.setId(node.getId());
            copy.setParentId(node.getParentId());
            copy.setName(node.getName());
            copy.setPerms(node.getPerms());
            copy.setMenuType(node.getMenuType());
            copy.setTargetApp(node.getTargetApp());
            copy.setIcon(node.getIcon());
            copy.setUrl(node.getUrl());
            copy.setComponent(node.getComponent());
            copy.setSortNo(node.getSortNo());
            copy.setChildren(children);
            return copy;
        }
        return null;
    }
}
