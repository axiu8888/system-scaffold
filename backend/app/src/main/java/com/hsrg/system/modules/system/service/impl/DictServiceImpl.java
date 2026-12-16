package com.hsrg.system.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.system.common.exception.BizException;
import com.hsrg.system.common.utils.IdUtils;
import com.hsrg.system.modules.recycle.service.RecycleService;
import com.hsrg.system.modules.system.dto.DictItemsVO;
import com.hsrg.system.modules.system.entity.SysDict;
import com.hsrg.system.modules.system.entity.SysDictItem;
import com.hsrg.system.modules.system.mapper.SysDictItemMapper;
import com.hsrg.system.modules.system.mapper.SysDictMapper;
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

    private final SysDictMapper dictMapper;
    private final SysDictItemMapper dictItemMapper;
    private final RecycleService recycleService;
    private final RedisTemplate<String, Object> redisTemplate;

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
        Map<String, List<SysDictItem>> cached = readCache();
        if (cached != null) {
            return cached;
        }
        // 字典本身被停用（status=0）时，其下所有项都不进入缓存；
        // 数据库旧数据 status 为 NULL 时按启用处理，避免升级脚本遗漏导致字典整体消失。
        List<SysDict> dicts = dictMapper.selectList(new LambdaQueryWrapper<SysDict>()
                .and(w -> w.isNull(SysDict::getStatus).or().eq(SysDict::getStatus, 1)));
        List<SysDictItem> items = dictItemMapper.selectList(new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getStatus, 1)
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
            redisTemplate.opsForValue().set(DICT_CACHE_KEY, result, 24, TimeUnit.HOURS);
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
    private Map<String, List<SysDictItem>> readCache() {
        Object cached;
        try {
            cached = redisTemplate.opsForValue().get(DICT_CACHE_KEY);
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

    private void evictCache() {
        try {
            redisTemplate.delete(DICT_CACHE_KEY);
        } catch (RuntimeException e) {
            log.warn("清理字典缓存失败，旧键需手工删除: {}", e.getMessage());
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
        evictCache();
        queryAllDictItems();
    }

    @Override
    public IPage<SysDictItem> itemList(Page<SysDictItem> page, String dictId, String itemText) {
        return dictItemMapper.selectPage(page, new LambdaQueryWrapper<SysDictItem>()
                .eq(StringUtils.hasText(dictId), SysDictItem::getDictId, dictId)
                .like(StringUtils.hasText(itemText), SysDictItem::getItemText, itemText)
                .orderByAsc(SysDictItem::getSortOrder));
    }

    @Override
    public void addItem(SysDictItem item) {
        if (!dictItemCheck(item.getDictId(), item.getItemValue(), null)) {
            throw new BizException("字典项值已存在");
        }
        item.setId(IdUtils.simpleUuid());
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
        if (!dictItemCheck(item.getDictId(), item.getItemValue(), item.getId())) {
            throw new BizException("字典项值已存在");
        }
        dictItemMapper.updateById(item);
        refreshCache();
    }

    @Override
    public void changeItemStatus(String id, Integer status) {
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
        Long count = dictItemMapper.selectCount(new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getDictId, dictId)
                .eq(SysDictItem::getItemValue, itemValue)
                .ne(StringUtils.hasText(id), SysDictItem::getId, id));
        return count == null || count == 0;
    }
}
