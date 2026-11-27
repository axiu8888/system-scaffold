package com.hsrg.scaffold.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hsrg.scaffold.common.exception.BizException;
import com.hsrg.scaffold.common.utils.IdUtils;
import com.hsrg.scaffold.common.utils.SecurityUtils;
import com.hsrg.scaffold.modules.recycle.service.RecycleService;
import com.hsrg.scaffold.modules.system.entity.*;
import com.hsrg.scaffold.modules.system.mapper.*;
import com.hsrg.scaffold.modules.system.entity.*;
import com.hsrg.scaffold.modules.system.mapper.*;
import com.hsrg.scaffold.modules.system.service.OrgService;
import com.hsrg.scaffold.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrgServiceImpl implements OrgService {

    private final SysOrgMapper orgMapper;
    private final SysOrgRoleMapper orgRoleMapper;
    private final SysOrgRolePermissionMapper orgRolePermissionMapper;
    private final SysOrgRoleUserMapper orgRoleUserMapper;
    private final SysOrgPermissionMapper orgPermissionMapper;
    private final SysUserOrgMapper userOrgMapper;
    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final RecycleService recycleService;

    @Override
    public List<SysOrg> queryTreeList() {
        List<SysOrg> all = orgMapper.selectList(new LambdaQueryWrapper<SysOrg>()
                .orderByAsc(SysOrg::getSortOrder));
        return buildTree(all);
    }

    @Override
    public List<SysOrg> queryMyOrgTreeList() {
        if (SecurityUtils.isSuperAdmin()) {
            return queryTreeList();
        }
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            return List.of();
        }
        Set<String> orgIds = userOrgMapper.selectList(new LambdaQueryWrapper<SysUserOrg>()
                        .eq(SysUserOrg::getUserId, loginUser.getUserId()))
                .stream().map(SysUserOrg::getOrgId).collect(Collectors.toSet());
        if (orgIds.isEmpty()) {
            return List.of();
        }
        List<SysOrg> all = orgMapper.selectList(new LambdaQueryWrapper<SysOrg>()
                .in(SysOrg::getId, orgIds)
                .orderByAsc(SysOrg::getSortOrder));
        return buildTree(all);
    }

    @Override
    public List<SysOrg> queryOrgTreeSync(String parentId) {
        return orgMapper.selectList(new LambdaQueryWrapper<SysOrg>()
                .eq(StringUtils.hasText(parentId), SysOrg::getParentId, parentId)
                .and(!StringUtils.hasText(parentId), w -> w.isNull(SysOrg::getParentId).or().eq(SysOrg::getParentId, ""))
                .orderByAsc(SysOrg::getSortOrder));
    }

    @Override
    public SysOrg getById(String id) {
        return orgMapper.selectById(id);
    }

    @Override
    public void add(SysOrg org) {
        org.setId(IdUtils.simpleUuid());
        if (org.getStatus() == null) {
            org.setStatus(1);
        }
        if (org.getDelFlag() == null) {
            org.setDelFlag(0);
        }
        orgMapper.insert(org);
    }

    @Override
    public void edit(SysOrg org) {
        assertParentNotSelfOrDescendant(org.getId(), org.getParentId());
        orgMapper.updateById(org);
    }

    @Override
    public void move(String id, String parentId) {
        SysOrg org = orgMapper.selectById(id);
        if (org == null) {
            throw new BizException("机构不存在");
        }
        assertParentNotSelfOrDescendant(id, parentId);
        org.setParentId(parentId);
        orgMapper.updateById(org);
    }

    /**
     * 校验父节点不能是自身或自身的后代，避免机构树形成环。
     * 从 parentId 沿 parentId 链向上追溯，若能遇到 id 则说明 parentId 位于 id 的子树内。
     */
    private void assertParentNotSelfOrDescendant(String id, String parentId) {
        if (!StringUtils.hasText(id) || !StringUtils.hasText(parentId) || "0".equals(parentId)) {
            return;
        }
        if (id.equals(parentId)) {
            throw new BizException("上级机构不能选择自身");
        }
        Set<String> visited = new HashSet<>();
        String current = parentId;
        while (StringUtils.hasText(current) && !"0".equals(current) && visited.add(current)) {
            if (id.equals(current)) {
                throw new BizException("上级机构不能选择自身或其下级机构");
            }
            SysOrg parent = orgMapper.selectById(current);
            if (parent == null) {
                break;
            }
            current = parent.getParentId();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String id) {
        SysOrg org = orgMapper.selectById(id);
        if (org == null) {
            return;
        }
        Long children = orgMapper.selectCount(new LambdaQueryWrapper<SysOrg>()
                .eq(SysOrg::getParentId, id));
        if (children != null && children > 0) {
            throw new BizException("存在子机构，禁止删除");
        }
        String group = IdUtils.simpleUuid();
        recycleService.moveToRecycle("sys_org", org.getId(), org.getOrgName(), org.getId(), group, org);

        // org roles + permissions + users
        List<SysOrgRole> orgRoles = orgRoleMapper.selectList(new LambdaQueryWrapper<SysOrgRole>()
                .eq(SysOrgRole::getOrgId, id));
        for (SysOrgRole orgRole : orgRoles) {
            List<SysOrgRolePermission> orps = orgRolePermissionMapper.selectList(
                    new LambdaQueryWrapper<SysOrgRolePermission>().eq(SysOrgRolePermission::getOrgRoleId, orgRole.getId()));
            for (SysOrgRolePermission orp : orps) {
                recycleService.moveToRecycle("sys_org_role_permission", orp.getId(), orgRole.getRoleName(), id, group, orp);
                orgRolePermissionMapper.deleteById(orp.getId());
            }
            List<SysOrgRoleUser> orus = orgRoleUserMapper.selectList(
                    new LambdaQueryWrapper<SysOrgRoleUser>().eq(SysOrgRoleUser::getOrgRoleId, orgRole.getId()));
            for (SysOrgRoleUser oru : orus) {
                recycleService.moveToRecycle("sys_org_role_user", oru.getId(), orgRole.getRoleName(), id, group, oru);
                orgRoleUserMapper.deleteById(oru.getId());
            }
            recycleService.moveToRecycle("sys_org_role", orgRole.getId(), orgRole.getRoleName(), id, group, orgRole);
            orgRoleMapper.deleteById(orgRole.getId());
        }

        List<SysOrgPermission> orgPerms = orgPermissionMapper.selectList(new LambdaQueryWrapper<SysOrgPermission>()
                .eq(SysOrgPermission::getOrgId, id));
        for (SysOrgPermission op : orgPerms) {
            recycleService.moveToRecycle("sys_org_permission", op.getId(), org.getOrgName(), id, group, op);
            orgPermissionMapper.deleteById(op.getId());
        }

        // org-scoped platform roles
        List<SysRole> roles = roleMapper.selectList(new LambdaQueryWrapper<SysRole>().eq(SysRole::getOrgId, id));
        for (SysRole role : roles) {
            List<SysRolePermission> rps = rolePermissionMapper.selectList(new LambdaQueryWrapper<SysRolePermission>()
                    .eq(SysRolePermission::getRoleId, role.getId()));
            for (SysRolePermission rp : rps) {
                recycleService.moveToRecycle("sys_role_permission", rp.getId(), role.getRoleName(), id, group, rp);
                rolePermissionMapper.deleteById(rp.getId());
            }
            recycleService.moveToRecycle("sys_role", role.getId(), role.getRoleName(), id, group, role);
            roleMapper.deleteById(role.getId());
        }

        List<SysUserOrg> userOrgs = userOrgMapper.selectList(new LambdaQueryWrapper<SysUserOrg>()
                .eq(SysUserOrg::getOrgId, id));
        for (SysUserOrg uo : userOrgs) {
            recycleService.moveToRecycle("sys_user_org", uo.getId(), org.getOrgName(), id, group, uo);
            userOrgMapper.deleteById(uo.getId());

            Long other = userOrgMapper.selectCount(new LambdaQueryWrapper<SysUserOrg>()
                    .eq(SysUserOrg::getUserId, uo.getUserId()));
            SysUser user = userMapper.selectById(uo.getUserId());
            if (user == null) {
                continue;
            }
            if (other == null || other == 0) {
                recycleService.moveToRecycle("sys_user", user.getId(), user.getUsername(), id, group, user);
                userMapper.deleteById(user.getId());
            } else if (id.equals(user.getOrgId())) {
                List<SysUserOrg> left = userOrgMapper.selectList(new LambdaQueryWrapper<SysUserOrg>()
                        .eq(SysUserOrg::getUserId, user.getId()));
                user.setOrgId(left.isEmpty() ? null : left.get(0).getOrgId());
                userMapper.updateById(user);
            }
        }

        orgMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<String> ids) {
        for (String id : ids) {
            delete(id);
        }
    }

    @Override
    public List<SysOrg> searchBy(String keyWord) {
        return orgMapper.selectList(new LambdaQueryWrapper<SysOrg>()
                .like(StringUtils.hasText(keyWord), SysOrg::getOrgName, keyWord)
                .or().like(StringUtils.hasText(keyWord), SysOrg::getOrgCode, keyWord)
                .orderByAsc(SysOrg::getSortOrder));
    }

    @Override
    public List<SysOrg> listAll() {
        return orgMapper.selectList(new LambdaQueryWrapper<SysOrg>().orderByAsc(SysOrg::getSortOrder));
    }

    private List<SysOrg> buildTree(List<SysOrg> list) {
        Map<String, SysOrg> map = new LinkedHashMap<>();
        for (SysOrg org : list) {
            org.setChildren(new ArrayList<>());
            map.put(org.getId(), org);
        }
        List<SysOrg> roots = new ArrayList<>();
        for (SysOrg org : list) {
            if (!StringUtils.hasText(org.getParentId()) || !map.containsKey(org.getParentId())) {
                roots.add(org);
            } else {
                map.get(org.getParentId()).getChildren().add(org);
            }
        }
        return roots;
    }
}
