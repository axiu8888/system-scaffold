package com.hsrg.scaffold.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hsrg.scaffold.common.exception.BizException;
import com.hsrg.scaffold.common.utils.IdUtils;
import com.hsrg.scaffold.common.utils.SecurityUtils;
import com.hsrg.scaffold.common.utils.TreeUtils;
import com.hsrg.scaffold.modules.recycle.service.RecycleService;
import com.hsrg.scaffold.modules.system.entity.*;
import com.hsrg.scaffold.modules.system.mapper.*;
import com.hsrg.scaffold.modules.system.entity.*;
import com.hsrg.scaffold.modules.system.mapper.*;
import com.hsrg.scaffold.modules.system.service.SysOrgService;
import com.hsrg.scaffold.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysOrgServiceImpl extends ServiceImpl<SysOrgMapper, SysOrg> implements SysOrgService {

    private final SysUserOrgMapper userOrgMapper;
    private final SysUserMapper userMapper;
    private final SysOrgRoleMapper orgRoleMapper;
    private final SysOrgRoleUserMapper orgRoleUserMapper;
    private final SysOrgRolePermissionMapper orgRolePermissionMapper;
    private final SysOrgPermissionMapper orgPermissionMapper;
    private final RecycleService recycleService;

    @Override
    public List<SysOrg> queryTreeList() {
        List<SysOrg> all;
        if (SecurityUtils.isSuperAdmin()) {
            all = this.list(new LambdaQueryWrapper<SysOrg>().orderByAsc(SysOrg::getSortOrder));
        } else {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            if (loginUser == null || !StringUtils.hasText(loginUser.getUserId())) {
                return List.of();
            }
            List<SysUserOrg> relations = userOrgMapper.selectList(new LambdaQueryWrapper<SysUserOrg>()
                    .eq(SysUserOrg::getUserId, loginUser.getUserId()));
            if (relations.isEmpty()) {
                return List.of();
            }
            Set<String> orgIds = relations.stream().map(SysUserOrg::getOrgId).collect(Collectors.toSet());
            all = this.list(new LambdaQueryWrapper<SysOrg>()
                    .in(SysOrg::getId, orgIds)
                    .orderByAsc(SysOrg::getSortOrder));
        }
        return TreeUtils.build(all, SysOrg::getId, SysOrg::getParentId, SysOrg::setChildren);
    }

    @Override
    public void addOrg(SysOrg org) {
        if (!StringUtils.hasText(org.getOrgName())) {
            throw new BizException("机构名称不能为空");
        }
        if (!StringUtils.hasText(org.getParentId())) {
            org.setParentId("0");
        }
        if (org.getStatus() == null) {
            org.setStatus(1);
        }
        this.save(org);
    }

    @Override
    public void editOrg(SysOrg org) {
        if (!StringUtils.hasText(org.getId())) {
            throw new BizException("机构ID不能为空");
        }
        this.updateById(org);
    }

    @Override
    public void moveOrg(String id, String parentId) {
        SysOrg org = this.getById(id);
        if (org == null) {
            throw new BizException("机构不存在");
        }
        if (id.equals(parentId)) {
            throw new BizException("不能移动到自身");
        }
        SysOrg patch = new SysOrg();
        patch.setId(id);
        patch.setParentId(StringUtils.hasText(parentId) ? parentId : "0");
        this.updateById(patch);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrg(String id) {
        SysOrg org = this.getById(id);
        if (org == null) {
            return;
        }
        long childCount = this.count(new LambdaQueryWrapper<SysOrg>().eq(SysOrg::getParentId, id));
        if (childCount > 0) {
            throw new BizException("存在子机构，不允许删除");
        }

        String cascadeGroup = IdUtils.simpleUuid();

        // soft-delete org roles + related
        List<SysOrgRole> orgRoles = orgRoleMapper.selectList(new LambdaQueryWrapper<SysOrgRole>()
                .eq(SysOrgRole::getOrgId, id));
        for (SysOrgRole role : orgRoles) {
            orgRoleUserMapper.delete(new LambdaQueryWrapper<SysOrgRoleUser>()
                    .eq(SysOrgRoleUser::getOrgRoleId, role.getId()));
            orgRolePermissionMapper.delete(new LambdaQueryWrapper<SysOrgRolePermission>()
                    .eq(SysOrgRolePermission::getOrgRoleId, role.getId()));
            orgRoleMapper.deleteById(role.getId());
            recycleService.moveToRecycle("sys_org_role", role.getId(), role.getRoleName(),
                    id, cascadeGroup, role);
        }

        // remove org permissions
        orgPermissionMapper.delete(new LambdaQueryWrapper<SysOrgPermission>()
                .eq(SysOrgPermission::getOrgId, id));

        // users bound to this org
        List<SysUserOrg> userOrgs = userOrgMapper.selectList(new LambdaQueryWrapper<SysUserOrg>()
                .eq(SysUserOrg::getOrgId, id));
        Set<String> userIds = userOrgs.stream().map(SysUserOrg::getUserId).collect(Collectors.toSet());

        // unbind user_org for this org
        userOrgMapper.delete(new LambdaQueryWrapper<SysUserOrg>().eq(SysUserOrg::getOrgId, id));

        // users only in this org -> soft delete
        for (String userId : userIds) {
            Long remain = userOrgMapper.selectCount(new LambdaQueryWrapper<SysUserOrg>()
                    .eq(SysUserOrg::getUserId, userId));
            if (remain == null || remain == 0) {
                SysUser user = userMapper.selectById(userId);
                if (user != null) {
                    userMapper.deleteById(userId);
                    recycleService.moveToRecycle("sys_user", userId, user.getUsername(),
                            id, cascadeGroup, user);
                }
            }
        }

        this.removeById(id);
        recycleService.moveToRecycle("sys_org", id, org.getOrgName(), id, cascadeGroup, org);
    }
}
