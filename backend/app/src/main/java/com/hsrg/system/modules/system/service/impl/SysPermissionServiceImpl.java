package com.hsrg.system.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hsrg.system.common.exception.BizException;
import com.hsrg.system.common.utils.IdUtils;
import com.hsrg.system.common.utils.SecurityUtils;
import com.hsrg.system.common.utils.TreeUtils;
import com.hsrg.system.modules.recycle.service.RecycleService;
import com.hsrg.system.modules.system.entity.*;
import com.hsrg.system.modules.system.mapper.*;
import com.hsrg.system.modules.system.entity.*;
import com.hsrg.system.modules.system.mapper.*;
import com.hsrg.system.modules.system.service.SysPermissionService;
import com.hsrg.system.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission>
        implements SysPermissionService {

    private final SysUserRoleMapper userRoleMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysOrgRoleUserMapper orgRoleUserMapper;
    private final SysOrgRolePermissionMapper orgRolePermissionMapper;
    private final SysOrgPermissionMapper orgPermissionMapper;
    private final SysPermissionDataRuleMapper dataRuleMapper;
    private final RecycleService recycleService;

    /** 菜单类型（字典 menu_type）：语义化字符串，见 docs/rbac-design-v2.md */
    private static final String MENU_TYPE_CATALOG = "catalog";
    private static final String MENU_TYPE_MENU = "menu";
    private static final String MENU_TYPE_BUTTON = "button";
    private static final String MENU_TYPE_TAB = "tab";

    private boolean isMenuType(SysPermission p, String... types) {
        if (p == null || p.getMenuType() == null) return false;
        for (String t : types) if (t.equals(p.getMenuType())) return true;
        return false;
    }

    @Override
    public Map<String, Object> getUserPermissionByToken() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            throw new BizException("未登录");
        }

        List<SysPermission> permissions;
        if (SecurityUtils.isSuperAdmin()) {
            permissions = this.list(new LambdaQueryWrapper<SysPermission>()
                    .orderByAsc(SysPermission::getSortNo));
        } else {
            Set<String> permIds = new HashSet<>();

            // from platform/org roles via sys_user_role
            List<String> roleIds = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                            .eq(SysUserRole::getUserId, loginUser.getUserId()))
                    .stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
            if (!roleIds.isEmpty()) {
                LambdaQueryWrapper<SysRolePermission> rpQw = new LambdaQueryWrapper<SysRolePermission>()
                        .in(SysRolePermission::getRoleId, roleIds);
                String targetApp = loginUser.getTargetApp();
                if (StringUtils.hasText(targetApp)) {
                    rpQw.and(w -> w.isNull(SysRolePermission::getTargetApp)
                            .or().eq(SysRolePermission::getTargetApp, "")
                            .or().eq(SysRolePermission::getTargetApp, targetApp));
                }
                rolePermissionMapper.selectList(rpQw).forEach(rp -> permIds.add(rp.getPermissionId()));
            }

            // from org roles
            if (StringUtils.hasText(loginUser.getOrgId())) {
                List<String> orgRoleIds = orgRoleUserMapper.selectList(new LambdaQueryWrapper<SysOrgRoleUser>()
                                .eq(SysOrgRoleUser::getUserId, loginUser.getUserId()))
                        .stream().map(SysOrgRoleUser::getOrgRoleId).collect(Collectors.toList());
                if (!orgRoleIds.isEmpty()) {
                    orgRolePermissionMapper.selectList(new LambdaQueryWrapper<SysOrgRolePermission>()
                                    .in(SysOrgRolePermission::getOrgRoleId, orgRoleIds)
                                    .eq(SysOrgRolePermission::getOrgId, loginUser.getOrgId()))
                            .forEach(orp -> permIds.add(orp.getPermissionId()));
                }

                // pool filter: must be in sys_org_permission for current org (skip if pool empty = not configured yet)
                Set<String> poolIds = orgPermissionMapper.selectList(new LambdaQueryWrapper<SysOrgPermission>()
                                .eq(SysOrgPermission::getOrgId, loginUser.getOrgId()))
                        .stream().map(SysOrgPermission::getPermissionId).collect(Collectors.toSet());
                if (!poolIds.isEmpty()) {
                    permIds.retainAll(poolIds);
                }
            }

            if (permIds.isEmpty()) {
                permissions = List.of();
            } else {
                permissions = this.list(new LambdaQueryWrapper<SysPermission>()
                        .in(SysPermission::getId, permIds)
                        .orderByAsc(SysPermission::getSortNo));
            }
        }

        List<SysPermission> menus = permissions.stream()
                .filter(p -> isMenuType(p, MENU_TYPE_CATALOG, MENU_TYPE_MENU, MENU_TYPE_TAB))
                .collect(Collectors.toList());
        List<SysPermission> menuTree = TreeUtils.build(menus, SysPermission::getId,
                SysPermission::getParentId, SysPermission::setChildren);

        List<Map<String, Object>> auth = permissions.stream()
                .filter(p -> isMenuType(p, MENU_TYPE_BUTTON, MENU_TYPE_TAB))
                .filter(p -> StringUtils.hasText(p.getPerms()))
                .map(p -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("action", p.getPerms());
                    m.put("type", p.getPermsType());
                    m.put("describe", p.getName());
                    return m;
                }).collect(Collectors.toList());

        List<Map<String, Object>> allAuth = permissions.stream()
                .filter(p -> StringUtils.hasText(p.getPerms()))
                .map(p -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("action", p.getPerms());
                    m.put("status", p.getStatus());
                    m.put("type", p.getPermsType());
                    m.put("describe", p.getName());
                    return m;
                }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("menu", toFrontMenus(menuTree));
        result.put("auth", auth);
        result.put("allAuth", allAuth);
        return result;
    }

    private List<Map<String, Object>> toFrontMenus(List<SysPermission> nodes) {
        if (nodes == null || nodes.isEmpty()) {
            return List.of();
        }
        List<Map<String, Object>> list = new ArrayList<>();
        for (SysPermission p : nodes) {
            boolean external = Boolean.TRUE.equals(p.getInternalOrExternal());
            String rawUrl = p.getUrl();
            boolean httpUrl = StringUtils.hasText(rawUrl) && rawUrl.matches("(?i)^https?://.*");
            boolean iframe = !external && (httpUrl || "system/Iframe".equals(p.getComponent()));

            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", p.getId());
            m.put("name", p.getName());
            if (iframe) {
                m.put("path", "/iframe/" + p.getId());
                m.put("component", "system/Iframe");
            } else {
                m.put("path", rawUrl);
                m.put("component", normalizeComponent(p.getComponent()));
            }
            m.put("redirect", p.getRedirect());
            m.put("route", p.getIsRoute() == null || p.getIsRoute() ? "1" : "0");
            m.put("internalOrExternal", external);
            Map<String, Object> meta = new LinkedHashMap<>();
            meta.put("title", p.getName());
            meta.put("icon", p.getIcon());
            meta.put("keepAlive", p.getKeepAlive());
            meta.put("hidden", p.getHidden());
            // alwaysShow：false 表示仅一个子菜单时自动隐藏父级；null 按 true 处理（维持现状）
            meta.put("alwaysShow", p.getAlwaysShow() == null || p.getAlwaysShow());
            meta.put("elementType", p.getMenuType());
            meta.put("targetApp", p.getTargetApp());
            meta.put("perms", p.getPerms());
            meta.put("internalOrExternal", external);
            if (iframe && httpUrl) {
                meta.put("frameSrc", rawUrl);
            } else if (iframe && StringUtils.hasText(p.getRedirect()) && p.getRedirect().matches("(?i)^https?://.*")) {
                meta.put("frameSrc", p.getRedirect());
            }
            if (external && httpUrl) {
                meta.put("link", rawUrl);
            }
            m.put("meta", meta);
            if (p.getChildren() != null && !p.getChildren().isEmpty()) {
                m.put("children", toFrontMenus(p.getChildren()));
            }
            list.add(m);
        }
        return list;
    }

    private String normalizeComponent(String component) {
        if (!StringUtils.hasText(component)) {
            return "RouteView";
        }
        if (component.startsWith("layouts/")) {
            return component.substring("layouts/".length());
        }
        return component;
    }

    @Override
    public List<SysPermission> queryTreeList() {
        List<SysPermission> list = this.list(new LambdaQueryWrapper<SysPermission>()
                .orderByAsc(SysPermission::getSortNo));
        return TreeUtils.build(list, SysPermission::getId, SysPermission::getParentId, SysPermission::setChildren);
    }

    @Override
    public void addPermission(SysPermission permission) {
        if (!StringUtils.hasText(permission.getParentId())) {
            permission.setParentId("");
        }
        this.save(permission);
    }

    @Override
    public void editPermission(SysPermission permission) {
        this.updateById(permission);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePermission(String id) {
        SysPermission perm = this.getById(id);
        if (perm == null) {
            return;
        }
        long children = this.count(new LambdaQueryWrapper<SysPermission>().eq(SysPermission::getParentId, id));
        if (children > 0) {
            throw new BizException("存在子菜单，不允许删除");
        }
        this.removeById(id);
        rolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getPermissionId, id));
        orgPermissionMapper.delete(new LambdaQueryWrapper<SysOrgPermission>()
                .eq(SysOrgPermission::getPermissionId, id));
        orgRolePermissionMapper.delete(new LambdaQueryWrapper<SysOrgRolePermission>()
                .eq(SysOrgRolePermission::getPermissionId, id));
        recycleService.moveToRecycle("sys_permission", id, perm.getName(), null, null, perm);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(String ids) {
        if (!StringUtils.hasText(ids)) {
            return;
        }
        for (String id : ids.split(",")) {
            if (StringUtils.hasText(id)) {
                deletePermission(id.trim());
            }
        }
    }

    @Override
    public List<String> queryRolePermission(String roleId, String targetApp) {
        LambdaQueryWrapper<SysRolePermission> qw = new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getRoleId, roleId);
        if (StringUtils.hasText(targetApp)) {
            qw.and(w -> w.eq(SysRolePermission::getTargetApp, targetApp)
                    .or().isNull(SysRolePermission::getTargetApp)
                    .or().eq(SysRolePermission::getTargetApp, ""));
        }
        return rolePermissionMapper.selectList(qw).stream()
                .map(SysRolePermission::getPermissionId)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRolePermission(String roleId, String permissionIds, String lastPermissionIds, String targetApp) {
        Set<String> newIds = splitIds(permissionIds);
        Set<String> oldIds = splitIds(lastPermissionIds);
        if (oldIds.isEmpty() && StringUtils.hasText(roleId)) {
            // load current if last not provided
            oldIds = new HashSet<>(queryRolePermission(roleId, targetApp));
        }
        Set<String> toAdd = new HashSet<>(newIds);
        toAdd.removeAll(oldIds);
        Set<String> toRemove = new HashSet<>(oldIds);
        toRemove.removeAll(newIds);

        for (String pid : toRemove) {
            LambdaQueryWrapper<SysRolePermission> delQw = new LambdaQueryWrapper<SysRolePermission>()
                    .eq(SysRolePermission::getRoleId, roleId)
                    .eq(SysRolePermission::getPermissionId, pid);
            if (StringUtils.hasText(targetApp)) {
                delQw.eq(SysRolePermission::getTargetApp, targetApp);
            }
            rolePermissionMapper.delete(delQw);
        }
        for (String pid : toAdd) {
            SysRolePermission rp = new SysRolePermission();
            rp.setId(IdUtils.simpleUuid());
            rp.setRoleId(roleId);
            rp.setPermissionId(pid);
            rp.setTargetApp(targetApp);
            rp.setOperateDate(OffsetDateTime.now());
            rolePermissionMapper.insert(rp);
        }
    }

    @Override
    public List<String> queryOrgPermission(String orgId) {
        return orgPermissionMapper.selectList(new LambdaQueryWrapper<SysOrgPermission>()
                        .eq(SysOrgPermission::getOrgId, orgId))
                .stream().map(SysOrgPermission::getPermissionId).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrgPermission(String orgId, String permissionIds, String lastPermissionIds) {
        Set<String> newIds = splitIds(permissionIds);
        Set<String> oldIds = splitIds(lastPermissionIds);
        if (oldIds.isEmpty()) {
            oldIds = new HashSet<>(queryOrgPermission(orgId));
        }
        Set<String> toAdd = new HashSet<>(newIds);
        toAdd.removeAll(oldIds);
        Set<String> toRemove = new HashSet<>(oldIds);
        toRemove.removeAll(newIds);

        for (String pid : toRemove) {
            orgPermissionMapper.delete(new LambdaQueryWrapper<SysOrgPermission>()
                    .eq(SysOrgPermission::getOrgId, orgId)
                    .eq(SysOrgPermission::getPermissionId, pid));
        }
        for (String pid : toAdd) {
            SysOrgPermission op = new SysOrgPermission();
            op.setId(IdUtils.simpleUuid());
            op.setOrgId(orgId);
            op.setPermissionId(pid);
            orgPermissionMapper.insert(op);
        }
    }

    @Override
    public List<SysPermissionDataRule> getPermRuleListByPermId(String permissionId) {
        return dataRuleMapper.selectList(new LambdaQueryWrapper<SysPermissionDataRule>()
                .eq(SysPermissionDataRule::getPermissionId, permissionId));
    }

    @Override
    public void addPermissionRule(SysPermissionDataRule rule) {
        dataRuleMapper.insert(rule);
    }

    @Override
    public void editPermissionRule(SysPermissionDataRule rule) {
        dataRuleMapper.updateById(rule);
    }

    @Override
    public void deletePermissionRule(String id) {
        dataRuleMapper.deleteById(id);
    }

    @Override
    public List<SysPermissionDataRule> queryPermissionRule(String permissionId) {
        return getPermRuleListByPermId(permissionId);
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
