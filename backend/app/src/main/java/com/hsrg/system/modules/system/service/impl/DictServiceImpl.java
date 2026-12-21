package com.hsrg.system.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.system.common.exception.BizException;
import com.hsrg.system.common.utils.IdUtils;
import com.hsrg.system.common.utils.SecurityUtils;
import com.hsrg.system.modules.recycle.service.RecycleService;
import com.hsrg.system.modules.system.dto.DictItemsVO;
import com.hsrg.system.modules.system.entity.SysDict;
import com.hsrg.system.modules.system.entity.SysDictItem;
import com.hsrg.system.modules.system.entity.SysRole;
import com.hsrg.system.modules.system.entity.SysUserRole;
import com.hsrg.system.modules.system.mapper.SysDictItemMapper;
import com.hsrg.system.modules.system.mapper.SysDictMapper;
import com.hsrg.system.modules.system.mapper.SysRoleMapper;
import com.hsrg.system.modules.system.mapper.SysUserRoleMapper;
import com.hsrg.system.modules.system.service.DictService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DictServiceImpl implements DictService {

    private static final String DICT_CACHE_KEY = "system:dict:all";
    /** 系统管理员角色编码：拥有此角色或超管可维护公共字典项 */
    private static final String ROLE_ADMIN_CODE = "ROLE_ADMIN";

    private final SysDictMapper dictMapper;
    private final SysDictItemMapper dictItemMapper;
    private final RecycleService recycleService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;

    /** 当前登录用户机构ID（未登录返回 null） */
    private String currentOrgId() {
        var user = SecurityUtils.getLoginUser();
        return user == null ? null : user.getOrgId();
    }

    @Override
    public boolean canManagePublic() {
        return canManagePublicDict();
    }

    /** 是否可维护公共字典项：超管 或 拥有 ROLE_ADMIN 角色 */
    private boolean canManagePublicDict() {
        if (SecurityUtils.isSuperAdmin()) return true;
        var user = SecurityUtils.getLoginUser();
        if (user == null) return false;
        List<String> roleIds = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, user.getUserId()))
                .stream().map(SysUserRole::getRoleId).toList();
        if (roleIds.isEmpty()) return false;
        Long adminCount = roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                .in(SysRole::getId, roleIds)
                .eq(SysRole::getRoleCode, ROLE_ADMIN_CODE));
        return adminCount != null && adminCount > 0;
    }

    /** 校验当前用户能否编辑/删除指定字典项 */
    private void assertCanEditItem(SysDictItem item) {
        String orgId = item.getOrgId();
        if (!StringUtils.hasText(orgId)) {
            // 公共项：仅管理员可维护
            if (!canManagePublicDict()) throw new BizException("公共字典项仅管理员可修改");
        } else {
            // 私有项：仅本机构可维护（管理员也不能跨机构改，避免误操作）
            String myOrg = currentOrgId();
            if (!orgId.equals(myOrg)) throw new BizException("只能修改本机构的字典项");
        }
    }

    @Override
    public IPage<SysDict> list(Page<SysDict> page, String dictName, String dictCode) {
        IPage<SysDict> result = dictMapper.selectPage(page, new LambdaQueryWrapper<SysDict>()
                .and(StringUtils.hasText(dictName) || StringUtils.hasText(dictCode), w -> {
                    boolean first = true;
                    if (StringUtils.hasText(dictName)) {
                        w.like(SysDict::getDictName, dictName);
                        first = false;
                    }
                    if (StringUtils.hasText(dictCode)) {
                        if (!first) {
                            w.or();
                        }
                        w.like(SysDict::getDictCode, dictCode);
                    }
                })
                .orderByDesc(SysDict::getCreateTime));
        fillDefaultText(result.getRecords());
        return result;
    }

    /** 列表里补上默认项的显示文本，省得前端只拿到一个 id */
    private void fillDefaultText(List<SysDict> dicts) {
        if (dicts == null || dicts.isEmpty()) {
            return;
        }
        List<String> itemIds = dicts.stream()
                .map(SysDict::getDefaultItemId)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();
        if (itemIds.isEmpty()) {
            return;
        }
        Map<String, String> textById = dictItemMapper.selectBatchIds(itemIds).stream()
                .collect(Collectors.toMap(SysDictItem::getId, SysDictItem::getItemText, (a, b) -> a));
        dicts.forEach(d -> {
            if (StringUtils.hasText(d.getDefaultItemId())) {
                d.setDefaultText(textById.get(d.getDefaultItemId()));
            }
        });
    }

    @Override
    public void add(SysDict dict) {
        Long count = dictMapper.selectCount(new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getDictCode, dict.getDictCode()));
        if (count != null && count > 0) {
            throw new BizException("字典编码已存在");
        }
        dict.setId(IdUtils.simpleUuid());
        if (dict.getStatus() == null) {
            dict.setStatus(1);
        }
        if (dict.getDelFlag() == null) {
            dict.setDelFlag(0);
        }
        dictMapper.insert(dict);
        refreshCache();
    }

    @Override
    public void edit(SysDict dict) {
        dictMapper.updateById(dict);
        refreshCache();
    }

    @Override
    public void changeDictStatus(String id, Integer status) {
        SysDict dict = new SysDict();
        dict.setId(id);
        dict.setStatus(status);
        dictMapper.updateById(dict);
        refreshCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String id) {
        SysDict dict = dictMapper.selectById(id);
        if (dict == null) {
            return;
        }
        String group = IdUtils.simpleUuid();
        recycleService.moveToRecycle("sys_dict", dict.getId(), dict.getDictName(), null, group, dict);
        List<SysDictItem> items = dictItemMapper.selectList(new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getDictId, id));
        for (SysDictItem item : items) {
            recycleService.moveToRecycle("sys_dict_item", item.getId(), item.getItemText(), null, group, item);
            dictItemMapper.deleteById(item.getId());
        }
        dictMapper.deleteById(id);
        refreshCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<String> ids) {
        for (String id : ids) {
            delete(id);
        }
    }

    @Override
    public DictItemsVO getDictItems(String dictCode) {
        SysDict dict = dictMapper.selectOne(new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getDictCode, dictCode));
        if (dict == null) {
            return DictItemsVO.of(List.of(), false, null, null, null);
        }
        List<SysDictItem> items = queryAllDictItems().getOrDefault(dictCode, List.of());
        boolean useDefault = Boolean.TRUE.equals(dict.getUseDefault());
        String defaultItemId = dict.getDefaultItemId();
        String defaultValue = null;
        String defaultText = null;
        // 默认项信息照常返回，由前端按 useDefault 决定要不要采用；
        // 默认项被停用/删除时这里取不到值，前端就退化成不预填。
        if (StringUtils.hasText(defaultItemId)) {
            for (SysDictItem item : items) {
                if (defaultItemId.equals(item.getId())) {
                    defaultValue = item.getItemValue();
                    defaultText = item.getItemText();
                    break;
                }
            }
        }
        return DictItemsVO.of(items, useDefault, defaultItemId, defaultValue, defaultText);
    }

    @Override
    public void setDefault(String dictId, String defaultItemId, Boolean useDefault) {
        // 默认项属于字典级配置，仅管理员可设置
        if (!canManagePublicDict()) {
            throw new BizException("设置默认项仅管理员可操作");
        }
        SysDict dict = dictMapper.selectById(dictId);
        if (dict == null) {
            throw new BizException("字典不存在");
        }
        // useDefault 传空表示不动开关，只改默认项
        boolean enable = useDefault == null ? Boolean.TRUE.equals(dict.getUseDefault()) : useDefault;
        String itemId = StringUtils.hasText(defaultItemId) ? defaultItemId.trim() : null;
        if (itemId != null) {
            SysDictItem item = dictItemMapper.selectById(itemId);
            if (item == null || !dictId.equals(item.getDictId())) {
                throw new BizException("默认项不属于该字典");
            }
            if (item.getStatus() == null || item.getStatus() != 1) {
                throw new BizException("默认项已停用，请先启用后再设为默认");
            }
        } else if (enable) {
            throw new BizException("请先选择默认项");
        }
        // updateById 会忽略 null 字段，清空 default_item_id 必须用 update wrapper
        dictMapper.update(null, new LambdaUpdateWrapper<SysDict>()
                .eq(SysDict::getId, dictId)
                .set(SysDict::getDefaultItemId, itemId)
                .set(SysDict::getUseDefault, enable));
        refreshCache();
    }

    /**
     * 字典项被删除或停用时，清理指向它的默认项引用，
     * 否则默认项会指向一个取不到值的 id，前端预填就失效了。
     */
    private void clearDefaultReference(String itemId) {
        if (!StringUtils.hasText(itemId)) {
            return;
        }
        SysDict dict = dictMapper.selectOne(new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getDefaultItemId, itemId));
        if (dict == null) {
            return;
        }
        dictMapper.update(null, new LambdaUpdateWrapper<SysDict>()
                .eq(SysDict::getId, dict.getId())
                .set(SysDict::getDefaultItemId, null)
                .set(SysDict::getUseDefault, false));
    }

    @Override
    public Map<String, List<SysDictItem>> queryAllDictItems() {
        String orgId = currentOrgId();
        String cacheKey = DICT_CACHE_KEY + ":" + (orgId == null ? "anon" : orgId);
        Map<String, List<SysDictItem>> cached = readCache(cacheKey);
        if (cached != null) {
            return cached;
        }
        // 字典本身被停用（status=0）时，其下所有项都不进入缓存；
        // 数据库旧数据 status 为 NULL 时按启用处理，避免升级脚本遗漏导致字典整体消失。
        List<SysDict> dicts = dictMapper.selectList(new LambdaQueryWrapper<SysDict>()
                .and(w -> w.isNull(SysDict::getStatus).or().eq(SysDict::getStatus, 1)));
        // 只取公共项 + 本机构私有项：org_id IS NULL OR org_id = 当前机构
        List<SysDictItem> items = dictItemMapper.selectList(new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getStatus, 1)
                .and(w -> w.isNull(SysDictItem::getOrgId)
                        .or(orgId != null, r -> r.eq(SysDictItem::getOrgId, orgId)))
                .orderByAsc(SysDictItem::getSortOrder));
        Map<String, String> idToCode = dicts.stream()
                .collect(Collectors.toMap(SysDict::getId, SysDict::getDictCode, (a, b) -> a));
        Map<String, List<SysDictItem>> result = new LinkedHashMap<>();
        for (SysDictItem item : items) {
            String code = idToCode.get(item.getDictId());
            if (code == null) {
                continue;
            }
            result.computeIfAbsent(code, k -> new ArrayList<>()).add(item);
        }
        try {
            redisTemplate.opsForValue().set(cacheKey, result, 24, TimeUnit.HOURS);
        } catch (RuntimeException e) {
            // 缓存不可用不影响业务，本次直接返回数据库结果
            log.warn("写入字典缓存失败，本次直接返回库结果: {}", e.getMessage());
        }
        return result;
    }

    /**
     * 字典缓存的序列化带类型信息（RedisConfig 启用了 defaultTyping），
     * 一旦实体类改名、换包或字段类型变化，旧缓存就再也反序列化不回来。
     * 这里把「读不到 / 类型对不上」统一当成缓存失效：清掉旧键，回源数据库重建，
     * 避免一次包重命名就把所有字典接口打成 500。
     */
    @SuppressWarnings("unchecked")
    private Map<String, List<SysDictItem>> readCache(String cacheKey) {
        Object cached;
        try {
            cached = redisTemplate.opsForValue().get(cacheKey);
        } catch (RuntimeException e) {
            log.warn("读取字典缓存失败，回源数据库: {}", e.getMessage());
            evictCache();
            return null;
        }
        if (!(cached instanceof Map<?, ?> map)) {
            return null;
        }
        for (Object value : map.values()) {
            if (!(value instanceof List<?> list)) {
                log.warn("字典缓存结构不匹配，按库重建");
                evictCache();
                return null;
            }
            if (!list.isEmpty() && !(list.get(0) instanceof SysDictItem)) {
                log.warn("字典缓存元素类型不匹配（多为实体类改名/换包），按库重建");
                evictCache();
                return null;
            }
        }
        return (Map<String, List<SysDictItem>>) map;
    }

    /** 清当前机构缓存（结构异常时调用） */
    private void evictCache() {
        String orgId = currentOrgId();
        evictCacheByPattern(DICT_CACHE_KEY + ":" + (orgId == null ? "anon" : orgId));
    }

    /** 清全部机构缓存：字典项增删改会影响公共项，需让所有机构重新加载 */
    private void evictAllDictCache() {
        evictCacheByPattern(DICT_CACHE_KEY + ":*");
        evictCacheByPattern(DICT_CACHE_KEY); // 兼容旧的无机构后缀键
    }

    private void evictCacheByPattern(String pattern) {
        try {
            var keys = redisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) redisTemplate.delete(keys);
        } catch (RuntimeException e) {
            log.warn("清理字典缓存失败 pattern={}: {}", pattern, e.getMessage());
        }
    }

    @Override
    public String getDictText(String dictCode, String key) {
        return getDictItems(dictCode).getItems().stream()
                .filter(i -> Objects.equals(key, i.getItemValue()))
                .map(SysDictItem::getItemText)
                .findFirst()
                .orElse(null);
    }

    @Override
    public void refreshCache() {
        evictAllDictCache();
    }

    @Override
    public IPage<SysDictItem> itemList(Page<SysDictItem> page, String dictId, String itemText) {
        String orgId = currentOrgId();
        return dictItemMapper.selectPage(page, new LambdaQueryWrapper<SysDictItem>()
                .eq(StringUtils.hasText(dictId), SysDictItem::getDictId, dictId)
                .like(StringUtils.hasText(itemText), SysDictItem::getItemText, itemText)
                // 管理列表同样只显示公共项 + 本机构私有项
                .and(w -> w.isNull(SysDictItem::getOrgId)
                        .or(orgId != null, r -> r.eq(SysDictItem::getOrgId, orgId)))
                .orderByAsc(SysDictItem::getSortOrder));
    }

    @Override
    public void addItem(SysDictItem item) {
        if (!dictItemCheck(item.getDictId(), item.getItemValue(), null)) {
            throw new BizException("字典项值已存在");
        }
        item.setId(IdUtils.simpleUuid());
        // 非管理员新增的字典项一律归属本机构（私有），防止伪造 org_id 建公共项
        if (!canManagePublicDict()) {
            item.setOrgId(currentOrgId());
        }
        if (item.getStatus() == null) {
            item.setStatus(1);
        }
        if (item.getDelFlag() == null) {
            item.setDelFlag(0);
        }
        dictItemMapper.insert(item);
        refreshCache();
    }

    @Override
    public void editItem(SysDictItem item) {
        SysDictItem existing = dictItemMapper.selectById(item.getId());
        if (existing == null) throw new BizException("字典项不存在");
        assertCanEditItem(existing);
        // 归属变更：仅管理员可改（公共↔私有）；非管理员强制保留原归属
        String targetOrgId = existing.getOrgId();
        if (canManagePublicDict()) {
            targetOrgId = item.getOrgId(); // 管理员可传 null(公共) 或机构ID(私有)
        }
        item.setOrgId(targetOrgId);
        // 按目标归属查重：改成公共时全局唯一，改成私有时公共+本机构唯一
        if (!dictItemCheck(item.getDictId(), item.getItemValue(), item.getId(), targetOrgId)) {
            throw new BizException("字典项值已存在");
        }
        dictItemMapper.updateById(item);
        refreshCache();
    }

    @Override
    public void changeItemStatus(String id, Integer status) {
        SysDictItem existing = dictItemMapper.selectById(id);
        if (existing == null) throw new BizException("字典项不存在");
        assertCanEditItem(existing);
        SysDictItem item = new SysDictItem();
        item.setId(id);
        item.setStatus(status);
        dictItemMapper.updateById(item);
        if (status != null && status != 1) {
            clearDefaultReference(id);
        }
        refreshCache();
    }

    @Override
    public void deleteItem(String id) {
        SysDictItem item = dictItemMapper.selectById(id);
        if (item == null) {
            return;
        }
        assertCanEditItem(item);
        recycleService.moveToRecycle("sys_dict_item", item.getId(), item.getItemText(), item.getOrgId(),
                IdUtils.simpleUuid(), item);
        dictItemMapper.deleteById(id);
        clearDefaultReference(id);
        refreshCache();
    }

    @Override
    public void deleteItemBatch(List<String> ids) {
        for (String id : ids) {
            deleteItem(id);
        }
    }

    @Override
    public boolean dictItemCheck(String dictId, String itemValue, String id) {
        return dictItemCheck(dictId, itemValue, id, currentOrgId());
    }

    /**
     * 按指定归属查重。
     * orgId 为空（公共项）：值全局唯一；orgId 非空（私有项）：公共项 + 该机构私有项内唯一。
     */
    private boolean dictItemCheck(String dictId, String itemValue, String id, String orgId) {
        LambdaQueryWrapper<SysDictItem> qw = new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getDictId, dictId)
                .eq(SysDictItem::getItemValue, itemValue)
                .ne(StringUtils.hasText(id), SysDictItem::getId, id);
        if (orgId == null) {
            // 公共项：全局唯一
        } else {
            qw.and(w -> w.isNull(SysDictItem::getOrgId)
                    .or(r -> r.eq(SysDictItem::getOrgId, orgId)));
        }
        Long count = dictItemMapper.selectCount(qw);
        return count == null || count == 0;
    }
}
