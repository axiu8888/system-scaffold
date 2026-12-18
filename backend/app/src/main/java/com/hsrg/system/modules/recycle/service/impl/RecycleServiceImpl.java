package com.hsrg.system.modules.recycle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hsrg.system.common.base.BaseLogicEntity;
import com.hsrg.system.common.exception.BizException;
import com.hsrg.system.common.utils.IdUtils;
import com.hsrg.system.common.utils.SecurityUtils;
import com.hsrg.system.config.SystemRecycleProperties;
import com.hsrg.system.modules.quartz.entity.SysQuartzJob;
import com.hsrg.system.modules.quartz.mapper.SysQuartzJobMapper;
import com.hsrg.system.modules.logicmenu.entity.LogicMenu;
import com.hsrg.system.modules.logicmenu.entity.LogicMenuColumn;
import com.hsrg.system.modules.logicmenu.entity.LogicMenuQuery;
import com.hsrg.system.modules.logicmenu.mapper.LogicMenuColumnMapper;
import com.hsrg.system.modules.logicmenu.mapper.LogicMenuMapper;
import com.hsrg.system.modules.logicmenu.mapper.LogicMenuQueryMapper;
import com.hsrg.system.modules.recycle.entity.SysRecycleArchive;
import com.hsrg.system.modules.recycle.entity.SysRecycleBin;
import com.hsrg.system.modules.recycle.mapper.RecycleSqlMapper;
import com.hsrg.system.modules.recycle.mapper.SysRecycleArchiveMapper;
import com.hsrg.system.modules.recycle.mapper.SysRecycleBinMapper;
import com.hsrg.system.modules.recycle.service.RecycleService;
import com.hsrg.system.modules.system.entity.*;
import com.hsrg.system.modules.system.mapper.*;
import com.hsrg.system.security.LoginUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecycleServiceImpl implements RecycleService {

    private static final Set<String> ALLOWED_TABLES = Set.of(
            "sys_user", "sys_org", "sys_role", "sys_dict", "sys_dict_item",
            "sys_permission", "sys_org_role", "sys_org_permission",
            "sys_user_org", "sys_user_role", "sys_role_permission",
            "sys_org_role_permission", "sys_org_role_user", "sys_permission_data_rule",
            "sys_quartz_job", "sys_logic_menu", "sys_logic_menu_column", "sys_logic_menu_query"
    );

    private static final Set<String> LOGIC_TABLES = Set.of(
            "sys_user", "sys_org", "sys_role", "sys_dict", "sys_dict_item",
            "sys_permission", "sys_org_role", "sys_permission_data_rule",
            "sys_quartz_job", "sys_logic_menu"
    );

    /** 逻辑菜单的配置子表：回收站里由菜单本体那条代表，不单独平铺显示（恢复/归档仍按 cascadeGroup 连带处理） */
    private static final Set<String> HIDDEN_CHILD_TABLES = Set.of(
            "sys_logic_menu", "sys_logic_menu_column", "sys_logic_menu_query"
    );

    private final SysRecycleBinMapper recycleBinMapper;
    private final SysRecycleArchiveMapper recycleArchiveMapper;
    private final RecycleSqlMapper recycleSqlMapper;
    private final SystemRecycleProperties recycleProperties;
    private final ObjectMapper objectMapper;

    private final SysUserMapper userMapper;
    private final SysOrgMapper orgMapper;
    private final SysRoleMapper roleMapper;
    private final SysDictMapper dictMapper;
    private final SysDictItemMapper dictItemMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysOrgRoleMapper orgRoleMapper;
    private final SysOrgPermissionMapper orgPermissionMapper;
    private final SysUserOrgMapper userOrgMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysOrgRolePermissionMapper orgRolePermissionMapper;
    private final SysOrgRoleUserMapper orgRoleUserMapper;
    private final SysPermissionDataRuleMapper permissionDataRuleMapper;
    private final SysQuartzJobMapper quartzJobMapper;
    private final LogicMenuMapper logicMenuMapper;
    private final LogicMenuColumnMapper logicMenuColumnMapper;
    private final LogicMenuQueryMapper logicMenuQueryMapper;

    @Override
    public String moveToRecycle(String tableName, String recordId, String recordName,
                                String orgId, String cascadeGroup, Object snapshot) {
        OffsetDateTime now = OffsetDateTime.now();
        LoginUser loginUser = SecurityUtils.getLoginUser();

        SysRecycleBin bin = new SysRecycleBin();
        bin.setId(IdUtils.simpleUuid());
        bin.setTableName(tableName);
        bin.setRecordId(recordId);
        bin.setRecordName(recordName);
        bin.setOrgId(orgId);
        bin.setCascadeGroup(StringUtils.hasText(cascadeGroup) ? cascadeGroup : IdUtils.simpleUuid());
        bin.setDeletedBy(loginUser != null ? loginUser.getUserId() : "system");
        bin.setDeletedByName(loginUser != null
                ? (StringUtils.hasText(loginUser.getRealname()) ? loginUser.getRealname() : loginUser.getUsername())
                : "system");
        bin.setDeletedAt(now);
        bin.setExpireAt(now.plusDays(recycleProperties.getRetainDays()));
        bin.setStatus(0);
        bin.setSnapshotJson(toJson(snapshot));
        bin.setCreateTime(now);
        recycleBinMapper.insert(bin);
        return bin.getCascadeGroup();
    }

    @Override
    public IPage<SysRecycleBin> list(Page<SysRecycleBin> page, String tableName, String orgId, Integer status) {
        LambdaQueryWrapper<SysRecycleBin> qw = new LambdaQueryWrapper<>();
        qw.eq(StringUtils.hasText(tableName), SysRecycleBin::getTableName, tableName)
                .eq(StringUtils.hasText(orgId), SysRecycleBin::getOrgId, orgId)
                .eq(status != null, SysRecycleBin::getStatus, status)
                .notIn(SysRecycleBin::getTableName, HIDDEN_CHILD_TABLES)
                .orderByDesc(SysRecycleBin::getDeletedAt);
        if (!SecurityUtils.isSuperAdmin()) {
            String currentOrg = SecurityUtils.getLoginUser() != null ? SecurityUtils.getLoginUser().getOrgId() : null;
            qw.eq(StringUtils.hasText(currentOrg), SysRecycleBin::getOrgId, currentOrg);
        }
        return recycleBinMapper.selectPage(page, qw);
    }

    @Override
    public List<SysRecycleBin> listByCascadeGroup(String cascadeGroup, int status) {
        if (!StringUtils.hasText(cascadeGroup)) return List.of();
        return recycleBinMapper.selectList(new LambdaQueryWrapper<SysRecycleBin>()
                .eq(SysRecycleBin::getCascadeGroup, cascadeGroup)
                .eq(SysRecycleBin::getStatus, status)
                .orderByAsc(SysRecycleBin::getTableName)
                .orderByAsc(SysRecycleBin::getRecordId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restore(List<String> ids, String cascadeGroup) {
        List<SysRecycleBin> bins = resolveBins(ids, cascadeGroup, 0);
        if (bins.isEmpty()) {
            throw new BizException("未找到可还原的回收站记录");
        }
        for (SysRecycleBin bin : bins) {
            restoreBusinessRow(bin.getTableName(), bin.getRecordId(), bin.getSnapshotJson());
            bin.setStatus(1);
            recycleBinMapper.updateById(bin);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void purge(List<String> ids) {
        if (!SecurityUtils.isSuperAdmin()) {
            throw new BizException("仅超级管理员可强制清理");
        }
        if (CollectionUtils.isEmpty(ids)) {
            throw new BizException("请选择要清理的记录");
        }
        List<SysRecycleBin> bins = recycleBinMapper.selectBatchIds(ids).stream()
                .filter(b -> b.getStatus() != null && b.getStatus() == 0)
                .toList();
        for (SysRecycleBin bin : bins) {
            archiveOne(bin);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int archiveExpired() {
        if (!recycleProperties.isArchiveEnabled()) {
            return 0;
        }
        List<SysRecycleBin> expired = recycleBinMapper.selectList(new LambdaQueryWrapper<SysRecycleBin>()
                .eq(SysRecycleBin::getStatus, 0)
                .lt(SysRecycleBin::getExpireAt, OffsetDateTime.now()));
        for (SysRecycleBin bin : expired) {
            archiveOne(bin);
        }
        return expired.size();
    }

    @Override
    public IPage<SysRecycleArchive> listArchive(Page<SysRecycleArchive> page, String tableName, String orgId) {
        LambdaQueryWrapper<SysRecycleArchive> qw = new LambdaQueryWrapper<>();
        qw.eq(StringUtils.hasText(tableName), SysRecycleArchive::getTableName, tableName)
                .eq(StringUtils.hasText(orgId), SysRecycleArchive::getOrgId, orgId)
                .isNull(SysRecycleArchive::getRestoredAt)
                .orderByDesc(SysRecycleArchive::getArchivedAt);
        if (!SecurityUtils.isSuperAdmin()) {
            String currentOrg = SecurityUtils.getLoginUser() != null ? SecurityUtils.getLoginUser().getOrgId() : null;
            qw.eq(StringUtils.hasText(currentOrg), SysRecycleArchive::getOrgId, currentOrg);
        }
        return recycleArchiveMapper.selectPage(page, qw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreFromArchive(List<String> ids, String cascadeGroup) {
        List<SysRecycleArchive> archives = new ArrayList<>();
        if (StringUtils.hasText(cascadeGroup)) {
            archives.addAll(recycleArchiveMapper.selectList(new LambdaQueryWrapper<SysRecycleArchive>()
                    .eq(SysRecycleArchive::getCascadeGroup, cascadeGroup)
                    .isNull(SysRecycleArchive::getRestoredAt)));
        }
        if (!CollectionUtils.isEmpty(ids)) {
            archives.addAll(recycleArchiveMapper.selectBatchIds(ids).stream()
                    .filter(a -> a.getRestoredAt() == null)
                    .toList());
        }
        if (archives.isEmpty()) {
            throw new BizException("未找到可还原的归档记录");
        }
        LoginUser loginUser = SecurityUtils.getLoginUser();
        OffsetDateTime now = OffsetDateTime.now();
        for (SysRecycleArchive archive : archives) {
            insertFromSnapshot(archive.getTableName(), archive.getSnapshotJson());
            archive.setRestoredAt(now);
            archive.setRestoredBy(loginUser != null ? loginUser.getUserId() : "system");
            recycleArchiveMapper.updateById(archive);
        }
    }

    private List<SysRecycleBin> resolveBins(List<String> ids, String cascadeGroup, int status) {
        List<SysRecycleBin> bins = new ArrayList<>();
        if (StringUtils.hasText(cascadeGroup)) {
            bins.addAll(recycleBinMapper.selectList(new LambdaQueryWrapper<SysRecycleBin>()
                    .eq(SysRecycleBin::getCascadeGroup, cascadeGroup)
                    .eq(SysRecycleBin::getStatus, status)));
        }
        if (!CollectionUtils.isEmpty(ids)) {
            bins.addAll(recycleBinMapper.selectBatchIds(ids).stream()
                    .filter(b -> b.getStatus() != null && b.getStatus() == status)
                    .toList());
        }
        return bins.stream().distinct().toList();
    }

    private void archiveOne(SysRecycleBin bin) {
        SysRecycleArchive archive = new SysRecycleArchive();
        archive.setId(IdUtils.simpleUuid());
        archive.setRecycleBinId(bin.getId());
        archive.setTableName(bin.getTableName());
        archive.setRecordId(bin.getRecordId());
        archive.setRecordName(bin.getRecordName());
        archive.setOrgId(bin.getOrgId());
        archive.setCascadeGroup(bin.getCascadeGroup());
        archive.setDeletedBy(bin.getDeletedBy());
        archive.setDeletedByName(bin.getDeletedByName());
        archive.setDeletedAt(bin.getDeletedAt());
        archive.setArchivedAt(OffsetDateTime.now());
        archive.setSnapshotJson(bin.getSnapshotJson());
        archive.setExtraJson(bin.getExtraJson());
        recycleArchiveMapper.insert(archive);

        physicalDelete(bin.getTableName(), bin.getRecordId());

        bin.setStatus(2);
        recycleBinMapper.updateById(bin);
    }

    private void restoreBusinessRow(String tableName, String recordId, String snapshotJson) {
        ensureAllowed(tableName);
        if (LOGIC_TABLES.contains(tableName)) {
            recycleSqlMapper.restoreLogic(tableName, recordId);
        } else {
            insertFromSnapshot(tableName, snapshotJson);
        }
    }

    private void insertFromSnapshot(String tableName, String snapshotJson) {
        ensureAllowed(tableName);
        try {
            switch (tableName) {
                case "sys_user" -> insertIfAbsent(userMapper, objectMapper.readValue(snapshotJson, SysUser.class));
                case "sys_org" -> insertIfAbsent(orgMapper, objectMapper.readValue(snapshotJson, SysOrg.class));
                case "sys_role" -> insertIfAbsent(roleMapper, objectMapper.readValue(snapshotJson, SysRole.class));
                case "sys_dict" -> insertIfAbsent(dictMapper, objectMapper.readValue(snapshotJson, SysDict.class));
                case "sys_dict_item" -> insertIfAbsent(dictItemMapper, objectMapper.readValue(snapshotJson, SysDictItem.class));
                case "sys_permission" -> insertIfAbsent(permissionMapper, objectMapper.readValue(snapshotJson, SysPermission.class));
                case "sys_org_role" -> insertIfAbsent(orgRoleMapper, objectMapper.readValue(snapshotJson, SysOrgRole.class));
                case "sys_org_permission" -> insertIfAbsent(orgPermissionMapper, objectMapper.readValue(snapshotJson, SysOrgPermission.class));
                case "sys_user_org" -> insertIfAbsent(userOrgMapper, objectMapper.readValue(snapshotJson, SysUserOrg.class));
                case "sys_user_role" -> insertIfAbsent(userRoleMapper, objectMapper.readValue(snapshotJson, SysUserRole.class));
                case "sys_role_permission" -> insertIfAbsent(rolePermissionMapper, objectMapper.readValue(snapshotJson, SysRolePermission.class));
                case "sys_org_role_permission" -> insertIfAbsent(orgRolePermissionMapper, objectMapper.readValue(snapshotJson, SysOrgRolePermission.class));
                case "sys_org_role_user" -> insertIfAbsent(orgRoleUserMapper, objectMapper.readValue(snapshotJson, SysOrgRoleUser.class));
                case "sys_permission_data_rule" -> insertIfAbsent(permissionDataRuleMapper, objectMapper.readValue(snapshotJson, SysPermissionDataRule.class));
                case "sys_quartz_job" -> insertIfAbsent(quartzJobMapper, objectMapper.readValue(snapshotJson, SysQuartzJob.class));
                case "sys_logic_menu" -> insertIfAbsent(logicMenuMapper, objectMapper.readValue(snapshotJson, LogicMenu.class));
                case "sys_logic_menu_column" -> insertIfAbsent(logicMenuColumnMapper, objectMapper.readValue(snapshotJson, LogicMenuColumn.class));
                case "sys_logic_menu_query" -> insertIfAbsent(logicMenuQueryMapper, objectMapper.readValue(snapshotJson, LogicMenuQuery.class));
                default -> throw new BizException("不支持还原的表: " + tableName);
            }
        } catch (JsonProcessingException e) {
            throw new BizException("快照解析失败: " + e.getMessage());
        }
    }

    private <T> void insertIfAbsent(BaseMapper<T> mapper, T entity) {
        Object id = getEntityId(entity);
        if (id != null && LOGIC_TABLES.contains(tableNameOf(entity))) {
            // 先尝试恢复逻辑删除行
            recycleSqlMapper.restoreLogic(tableNameOf(entity), String.valueOf(id));
        }
        if (id != null) {
            T existing = mapper.selectById((java.io.Serializable) id);
            if (existing != null) {
                if (entity instanceof BaseLogicEntity logic) {
                    logic.setDelFlag(0);
                }
                mapper.updateById(entity);
                return;
            }
        }
        if (entity instanceof BaseLogicEntity logic) {
            logic.setDelFlag(0);
        }
        // 若仍被逻辑删除挡住，用物理插入前先 restore
        try {
            mapper.insert(entity);
        } catch (Exception e) {
            log.warn("insert snapshot failed, try restore+update: {}", e.getMessage());
            if (id != null && LOGIC_TABLES.contains(tableNameOf(entity))) {
                recycleSqlMapper.restoreLogic(tableNameOf(entity), String.valueOf(id));
                if (entity instanceof BaseLogicEntity logic) {
                    logic.setDelFlag(0);
                }
                mapper.updateById(entity);
            } else {
                throw e;
            }
        }
    }

    private String tableNameOf(Object entity) {
        if (entity instanceof SysUser) return "sys_user";
        if (entity instanceof SysOrg) return "sys_org";
        if (entity instanceof SysRole) return "sys_role";
        if (entity instanceof SysDict) return "sys_dict";
        if (entity instanceof SysDictItem) return "sys_dict_item";
        if (entity instanceof SysPermission) return "sys_permission";
        if (entity instanceof SysOrgRole) return "sys_org_role";
        if (entity instanceof SysPermissionDataRule) return "sys_permission_data_rule";
        if (entity instanceof SysQuartzJob) return "sys_quartz_job";
        if (entity instanceof LogicMenu) return "sys_logic_menu";
        return "";
    }

    private Object getEntityId(Object entity) {
        try {
            return entity.getClass().getMethod("getId").invoke(entity);
        } catch (Exception e) {
            return null;
        }
    }

    private void physicalDelete(String tableName, String recordId) {
        ensureAllowed(tableName);
        recycleSqlMapper.physicalDelete(tableName, recordId);
    }

    private void ensureAllowed(String tableName) {
        if (!ALLOWED_TABLES.contains(tableName)) {
            throw new BizException("不支持的表: " + tableName);
        }
    }

    private String toJson(Object snapshot) {
        if (snapshot == null) {
            return "{}";
        }
        if (snapshot instanceof String s) {
            return s;
        }
        try {
            return objectMapper.writeValueAsString(snapshot);
        } catch (JsonProcessingException e) {
            throw new BizException("快照序列化失败: " + e.getMessage());
        }
    }
}
