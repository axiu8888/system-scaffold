package com.hsrg.system.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hsrg.system.common.exception.BizException;
import com.hsrg.system.common.utils.IdUtils;
import com.hsrg.system.common.utils.SecurityUtils;
import com.hsrg.system.modules.recycle.service.RecycleService;
import com.hsrg.system.modules.system.entity.*;
import com.hsrg.system.modules.system.mapper.*;
import com.hsrg.system.modules.system.entity.SysOrgPermission;
import com.hsrg.system.modules.system.entity.SysPermission;
import com.hsrg.system.modules.system.entity.SysPermissionDataRule;
import com.hsrg.system.modules.system.entity.SysRolePermission;
import com.hsrg.system.modules.system.mapper.SysOrgPermissionMapper;
import com.hsrg.system.modules.system.mapper.SysPermissionDataRuleMapper;
import com.hsrg.system.modules.system.mapper.SysPermissionMapper;
import com.hsrg.system.modules.system.mapper.SysRolePermissionMapper;
import com.hsrg.system.modules.system.service.PermissionService;
import com.hsrg.system.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final SysPermissionMapper permissionMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysOrgPermissionMapper orgPermissionMapper;
    private final SysPermissionDataRuleMapper dataRuleMapper;
    private final RecycleService recycleService;

    /** 菜单类型（字典 menu_type）：语义化字符串，见 docs/rbac-design-v2.md */
    private static final String MENU_TYPE_CATALOG = "catalog";
    private static final String MENU_TYPE_MENU = "menu";
    private static final String MENU_TYPE_BUTTON = "button";
    private static final String MENU_TYPE_TAB = "tab";

    /** 判断权限项是否为指定菜单类型之一 */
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
        String targetApp = StringUtils.hasText(loginUser.getTargetApp()) ? loginUser.getTargetApp() : "web_admin";
        List<SysPermission> permissions;
        if (SecurityUtils.isSuperAdmin()) {
            permissions = permissionMapper.selectList(new LambdaQueryWrapper<SysPermission>()
                    .eq(SysPermission::getStatus, 1)
                    .orderByAsc(SysPermission::getSortNo));
        } else {
            permissions = permissionMapper.queryByUser(loginUser.getUsername(), loginUser.getOrgId(), targetApp);
            // 机构权限池：仅在已配置时收紧；池为空表示尚未配置，不能当成「全拒绝」
            if (StringUtils.hasText(loginUser.getOrgId())) {
                Set<String> pool = orgPermissionMapper.selectList(new LambdaQueryWrapper<SysOrgPermission>()
                                .eq(SysOrgPermission::getOrgId, loginUser.getOrgId()))
                        .stream().map(SysOrgPermission::getPermissionId).collect(Collectors.toSet());
                if (!pool.isEmpty()) {
                    permissions = permissions.stream()
                            .filter(p -> pool.contains(p.getId()))
                            .collect(Collectors.toList());
                }
            }
        }
        // 按归属端裁剪，再按元素类型分流：菜单/Tab 进菜单树，按钮/Tab 进权限码
        permissions = filterByTargetApp(permissions, targetApp);
        List<SysPermission> menus = permissions.stream()
                .filter(p -> isMenuType(p, MENU_TYPE_CATALOG, MENU_TYPE_MENU, MENU_TYPE_TAB))
                .collect(Collectors.toList());
        List<Map<String, Object>> auth = permissions.stream()
                .filter(p -> isMenuType(p, MENU_TYPE_BUTTON, MENU_TYPE_TAB))
                .filter(p -> StringUtils.hasText(p.getPerms()))
                .map(p -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("action", p.getPerms());
                    m.put("type", p.getPermsType());
                    m.put("describe", p.getName());
                    return m;
                })
                .collect(Collectors.toList());
        List<Map<String, Object>> allAuth = permissions.stream()
                .filter(p -> StringUtils.hasText(p.getPerms()))
                .map(p -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("action", p.getPerms());
                    m.put("status", p.getStatus());
                    m.put("type", p.getPermsType());
                    m.put("describe", p.getName());
                    return m;
                })
                .collect(Collectors.toList());
        Map<String, Object> result = new HashMap<>();
        result.put("menu", toFrontMenus(buildTree(menus)));
        result.put("auth", auth);
        result.put("allAuth", allAuth);
        return result;
    }

    @Override
    public List<String> getPermCode() {
        Map<String, Object> map = getUserPermissionByToken();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> auth = (List<Map<String, Object>>) map.get("auth");
        if (auth == null || auth.isEmpty()) {
            return List.of();
        }
        return auth.stream()
                .map(m -> Objects.toString(m.get("action"), null))
                .filter(StringUtils::hasText)
                .collect(Collectors.toList());
    }

    @Override
    public List<SysPermission> listAll() {
        return buildTree(permissionMapper.selectList(new LambdaQueryWrapper<SysPermission>()
                .orderByAsc(SysPermission::getSortNo)));
    }

    @Override
    public List<SysPermission> queryTreeList() {
        return listAll();
    }

    @Override
    public void add(SysPermission permission) {
        permission.setId(IdUtils.simpleUuid());
        if (permission.getDelFlag() == null) {
            permission.setDelFlag(0);
        }
        permissionMapper.insert(permission);
    }

    @Override
    public void edit(SysPermission permission) {
        permissionMapper.updateById(permission);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String id) {
        SysPermission permission = permissionMapper.selectById(id);
        if (permission == null) {
            throw new BizException("菜单不存在");
        }
        Long childCount = permissionMapper.selectCount(new LambdaQueryWrapper<SysPermission>()
                .eq(SysPermission::getParentId, id));
        if (childCount != null && childCount > 0) {
            throw new BizException("请先删除子菜单");
        }
        String group = IdUtils.simpleUuid();
        recycleService.moveToRecycle("sys_permission", permission.getId(), permission.getName(),
                null, group, permission);
        permissionMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<String> ids) {
        for (String id : ids) {
            delete(id);
        }
    }

    @Override
    public List<String> queryRolePermission(String roleId, String targetApp) {
        LambdaQueryWrapper<SysRolePermission> qw = new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getRoleId, roleId);
        // 未指定端时返回该角色全部授权；指定端时兼容 null/空/该端
        if (StringUtils.hasText(targetApp)) {
            qw.and(w -> w.isNull(SysRolePermission::getTargetApp)
                    .or().eq(SysRolePermission::getTargetApp, "")
                    .or().eq(SysRolePermission::getTargetApp, targetApp));
        }
        return rolePermissionMapper.selectList(qw).stream()
                .map(SysRolePermission::getPermissionId)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRolePermission(String roleId, String permissionIds, String lastPermissionIds, String targetApp) {
        // 未传 targetApp 时存 null，与超管种子、query 未传参一致；避免写成 web_admin 后回显为空
        String app = StringUtils.hasText(targetApp) ? targetApp : null;
        LambdaQueryWrapper<SysRolePermission> delQw = new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getRoleId, roleId);
        if (StringUtils.hasText(app)) {
            delQw.and(w -> w.isNull(SysRolePermission::getTargetApp)
                    .or().eq(SysRolePermission::getTargetApp, "")
                    .or().eq(SysRolePermission::getTargetApp, app));
        } else {
            // 覆盖管理端默认授权：清理 null / 空 / web_admin，避免历史脏数据导致「勾了却回显不上」
            delQw.and(w -> w.isNull(SysRolePermission::getTargetApp)
                    .or().eq(SysRolePermission::getTargetApp, "")
                    .or().eq(SysRolePermission::getTargetApp, "web_admin"));
        }
        rolePermissionMapper.delete(delQw);
        if (!StringUtils.hasText(permissionIds)) {
            return;
        }
        for (String pid : permissionIds.split(",")) {
            String permissionId = pid.trim();
            if (!StringUtils.hasText(permissionId)) {
                continue;
            }
            SysRolePermission rp = new SysRolePermission();
            rp.setId(IdUtils.simpleUuid());
            rp.setRoleId(roleId);
            rp.setPermissionId(permissionId);
            rp.setTargetApp(app);
            rolePermissionMapper.insert(rp);
        }
    }

    @Override
    public List<SysPermission> appTree() {
        return queryTreeList();
    }

    @Override
    public List<SysPermissionDataRule> getPermRuleListByPermId(String permissionId) {
        return dataRuleMapper.selectList(new LambdaQueryWrapper<SysPermissionDataRule>()
                .eq(SysPermissionDataRule::getPermissionId, permissionId));
    }

    @Override
    public void addPermissionRule(SysPermissionDataRule rule) {
        rule.setId(IdUtils.simpleUuid());
        if (rule.getDelFlag() == null) {
            rule.setDelFlag(0);
        }
        dataRuleMapper.insert(rule);
    }

    @Override
    public void editPermissionRule(SysPermissionDataRule rule) {
        dataRuleMapper.updateById(rule);
    }

    @Override
    public void deletePermissionRule(String id) {
        SysPermissionDataRule rule = dataRuleMapper.selectById(id);
        if (rule != null) {
            recycleService.moveToRecycle("sys_permission_data_rule", rule.getId(), rule.getRuleName(),
                    null, IdUtils.simpleUuid(), rule);
            dataRuleMapper.deleteById(id);
        }
    }

    @Override
    public List<SysPermissionDataRule> queryPermissionRule(String permissionId) {
        return getPermRuleListByPermId(permissionId);
    }

    @Override
    public List<String> queryOrgPermission(String orgId) {
        return orgPermissionMapper.selectList(new LambdaQueryWrapper<SysOrgPermission>()
                        .eq(SysOrgPermission::getOrgId, orgId))
                .stream().map(SysOrgPermission::getPermissionId).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrgPermission(String orgId, String permissionIds) {
        orgPermissionMapper.delete(new LambdaQueryWrapper<SysOrgPermission>()
                .eq(SysOrgPermission::getOrgId, orgId));
        if (!StringUtils.hasText(permissionIds)) {
            return;
        }
        for (String pid : permissionIds.split(",")) {
            String permissionId = pid.trim();
            if (!StringUtils.hasText(permissionId)) {
                continue;
            }
            SysOrgPermission op = new SysOrgPermission();
            op.setId(IdUtils.simpleUuid());
            op.setOrgId(orgId);
            op.setPermissionId(permissionId);
            orgPermissionMapper.insert(op);
        }
    }

    /**
     * 按归属端裁剪权限：只保留 target_app = all 或 = 当前端的权限项。
     * 超管登录时不走角色授权查询，这一步是多端菜单互相隔离的关键。
     * 归属端为空的旧数据一律保留，兼容尚未执行新 SQL 的库。
     */
    private List<SysPermission> filterByTargetApp(List<SysPermission> permissions, String targetApp) {
        if (permissions == null || permissions.isEmpty() || !StringUtils.hasText(targetApp)) {
            return permissions;
        }
        return permissions.stream()
                .filter(p -> !StringUtils.hasText(p.getTargetApp())
                        || "all".equalsIgnoreCase(p.getTargetApp())
                        || targetApp.equalsIgnoreCase(p.getTargetApp()))
                .collect(Collectors.toList());
    }

    private List<SysPermission> buildTree(List<SysPermission> list) {
        Map<String, SysPermission> map = new LinkedHashMap<>();
        for (SysPermission p : list) {
            p.setChildren(new ArrayList<>());
            map.put(p.getId(), p);
        }
        List<SysPermission> roots = new ArrayList<>();
        for (SysPermission p : list) {
            if (!StringUtils.hasText(p.getParentId()) || !map.containsKey(p.getParentId())) {
                roots.add(p);
            } else {
                map.get(p.getParentId()).getChildren().add(p);
            }
        }
        return roots;
    }

    /** 前端路由/菜单约定：path + component + meta，而不是实体字段 url */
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
}
