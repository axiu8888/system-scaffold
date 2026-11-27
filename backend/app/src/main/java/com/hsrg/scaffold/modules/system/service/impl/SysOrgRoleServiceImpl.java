package com.hsrg.scaffold.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hsrg.scaffold.common.exception.BizException;
import com.hsrg.scaffold.common.utils.IdUtils;
import com.hsrg.scaffold.common.utils.TreeUtils;
import com.hsrg.scaffold.modules.recycle.service.RecycleService;
import com.hsrg.scaffold.modules.system.entity.*;
import com.hsrg.scaffold.modules.system.mapper.*;
import com.hsrg.scaffold.modules.system.entity.*;
import com.hsrg.scaffold.modules.system.mapper.*;
import com.hsrg.scaffold.modules.system.service.SysOrgRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysOrgRoleServiceImpl extends ServiceImpl<SysOrgRoleMapper, SysOrgRole> implements SysOrgRoleService {

    private final SysOrgRolePermissionMapper orgRolePermissionMapper;
    private final SysOrgRoleUserMapper orgRoleUserMapper;
    private final SysOrgPermissionMapper orgPermissionMapper;
    private final SysPermissionMapper permissionMapper;
    private final RecycleService recycleService;

    @Override
    public IPage<SysOrgRole> queryPage(Page<SysOrgRole> page, String orgId, String roleName) {
        return this.page(page, new LambdaQueryWrapper<SysOrgRole>()
                .eq(StringUtils.hasText(orgId), SysOrgRole::getOrgId, orgId)
                .like(StringUtils.hasText(roleName), SysOrgRole::getRoleName, roleName)
                .orderByDesc(SysOrgRole::getCreateTime));
    }

    @Override
    public void addOrgRole(SysOrgRole role) {
        if (!StringUtils.hasText(role.getOrgId())) {
            throw new BizException("机构ID不能为空");
        }
        if (!StringUtils.hasText(role.getRoleName())) {
            throw new BizException("角色名称不能为空");
        }
        this.save(role);
    }

    @Override
    public void editOrgRole(SysOrgRole role) {
        this.updateById(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrgRole(String id) {
        SysOrgRole role = this.getById(id);
        if (role == null) {
            return;
        }
        orgRolePermissionMapper.delete(new LambdaQueryWrapper<SysOrgRolePermission>()
                .eq(SysOrgRolePermission::getOrgRoleId, id));
        orgRoleUserMapper.delete(new LambdaQueryWrapper<SysOrgRoleUser>()
                .eq(SysOrgRoleUser::getOrgRoleId, id));
        this.removeById(id);
        recycleService.moveToRecycle("sys_org_role", id, role.getRoleName(), role.getOrgId(), null, role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(String ids) {
        if (!StringUtils.hasText(ids)) {
            return;
        }
        for (String id : ids.split(",")) {
            if (StringUtils.hasText(id)) {
                deleteOrgRole(id.trim());
            }
        }
    }

    @Override
    public List<String> queryOrgRolePermission(String orgRoleId) {
        return orgRolePermissionMapper.selectList(new LambdaQueryWrapper<SysOrgRolePermission>()
                        .eq(SysOrgRolePermission::getOrgRoleId, orgRoleId))
                .stream().map(SysOrgRolePermission::getPermissionId).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrgRolePermission(String orgId, String orgRoleId, String permissionIds, String lastPermissionIds) {
        Set<String> newIds = splitIds(permissionIds);
        Set<String> oldIds = splitIds(lastPermissionIds);
        if (oldIds.isEmpty()) {
            oldIds = new HashSet<>(queryOrgRolePermission(orgRoleId));
        }
        Set<String> toAdd = new HashSet<>(newIds);
        toAdd.removeAll(oldIds);
        Set<String> toRemove = new HashSet<>(oldIds);
        toRemove.removeAll(newIds);

        for (String pid : toRemove) {
            orgRolePermissionMapper.delete(new LambdaQueryWrapper<SysOrgRolePermission>()
                    .eq(SysOrgRolePermission::getOrgRoleId, orgRoleId)
                    .eq(SysOrgRolePermission::getPermissionId, pid));
        }
        for (String pid : toAdd) {
            SysOrgRolePermission orp = new SysOrgRolePermission();
            orp.setId(IdUtils.simpleUuid());
            orp.setOrgId(orgId);
            orp.setOrgRoleId(orgRoleId);
            orp.setPermissionId(pid);
            orp.setOperateDate(OffsetDateTime.now());
            orgRolePermissionMapper.insert(orp);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void orgRoleUserAdd(String orgRoleId, List<String> userIdList) {
        if (!StringUtils.hasText(orgRoleId) || userIdList == null) {
            return;
        }
        for (String userId : userIdList) {
            Long cnt = orgRoleUserMapper.selectCount(new LambdaQueryWrapper<SysOrgRoleUser>()
                    .eq(SysOrgRoleUser::getOrgRoleId, orgRoleId)
                    .eq(SysOrgRoleUser::getUserId, userId));
            if (cnt != null && cnt > 0) {
                continue;
            }
            SysOrgRoleUser oru = new SysOrgRoleUser();
            oru.setId(IdUtils.simpleUuid());
            oru.setOrgRoleId(orgRoleId);
            oru.setUserId(userId);
            orgRoleUserMapper.insert(oru);
        }
    }

    @Override
    public void orgRoleUserDelete(String orgRoleId, String userId) {
        orgRoleUserMapper.delete(new LambdaQueryWrapper<SysOrgRoleUser>()
                .eq(StringUtils.hasText(orgRoleId), SysOrgRoleUser::getOrgRoleId, orgRoleId)
                .eq(StringUtils.hasText(userId), SysOrgRoleUser::getUserId, userId));
    }

    @Override
    public List<SysOrgRole> getOrgRoleByUserId(String userId) {
        List<String> roleIds = orgRoleUserMapper.selectList(new LambdaQueryWrapper<SysOrgRoleUser>()
                        .eq(SysOrgRoleUser::getUserId, userId))
                .stream().map(SysOrgRoleUser::getOrgRoleId).collect(Collectors.toList());
        if (roleIds.isEmpty()) {
            return List.of();
        }
        return this.listByIds(roleIds);
    }

    @Override
    public List<SysPermission> queryTreeListForOrgRole(String orgId) {
        List<String> poolIds = orgPermissionMapper.selectList(new LambdaQueryWrapper<SysOrgPermission>()
                        .eq(SysOrgPermission::getOrgId, orgId))
                .stream().map(SysOrgPermission::getPermissionId).collect(Collectors.toList());
        if (poolIds.isEmpty()) {
            return List.of();
        }
        List<SysPermission> list = permissionMapper.selectList(new LambdaQueryWrapper<SysPermission>()
                .in(SysPermission::getId, poolIds)
                .orderByAsc(SysPermission::getSortNo));
        return TreeUtils.build(list, SysPermission::getId, SysPermission::getParentId, SysPermission::setChildren);
    }

    private Set<String> splitIds(String ids) {
        if (!StringUtils.hasText(ids)) {
            return new HashSet<>();
        }
        return Arrays.stream(ids.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .collect(Collectors.toCollection(HashSet::new));
    }
}
