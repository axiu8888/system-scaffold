package com.hsrg.scaffold.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.scaffold.common.exception.BizException;
import com.hsrg.scaffold.common.utils.IdUtils;
import com.hsrg.scaffold.modules.recycle.service.RecycleService;
import com.hsrg.scaffold.modules.system.entity.SysDict;
import com.hsrg.scaffold.modules.system.entity.SysDictItem;
import com.hsrg.scaffold.modules.system.mapper.SysDictItemMapper;
import com.hsrg.scaffold.modules.system.mapper.SysDictMapper;
import com.hsrg.scaffold.modules.system.service.DictService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DictServiceImpl implements DictService {

    private static final String DICT_CACHE_KEY = "scaffold:dict:all";

    private final SysDictMapper dictMapper;
    private final SysDictItemMapper dictItemMapper;
    private final RecycleService recycleService;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public IPage<SysDict> list(Page<SysDict> page, String dictName, String dictCode) {
        return dictMapper.selectPage(page, new LambdaQueryWrapper<SysDict>()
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
    }

    @Override
    public void add(SysDict dict) {
        Long count = dictMapper.selectCount(new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getDictCode, dict.getDictCode()));
        if (count != null && count > 0) {
            throw new BizException("字典编码已存在");
        }
        dict.setId(IdUtils.simpleUuid());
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
    @SuppressWarnings("unchecked")
    public List<SysDictItem> getDictItems(String dictCode) {
        Map<String, List<SysDictItem>> all = queryAllDictItems();
        return all.getOrDefault(dictCode, List.of());
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, List<SysDictItem>> queryAllDictItems() {
        Object cached = redisTemplate.opsForValue().get(DICT_CACHE_KEY);
        if (cached instanceof Map<?, ?> map) {
            return (Map<String, List<SysDictItem>>) map;
        }
        List<SysDict> dicts = dictMapper.selectList(new LambdaQueryWrapper<>());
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
        redisTemplate.opsForValue().set(DICT_CACHE_KEY, result, 24, TimeUnit.HOURS);
        return result;
    }

    @Override
    public String getDictText(String dictCode, String key) {
        return getDictItems(dictCode).stream()
                .filter(i -> Objects.equals(key, i.getItemValue()))
                .map(SysDictItem::getItemText)
                .findFirst()
                .orElse(null);
    }

    @Override
    public void refreshCache() {
        redisTemplate.delete(DICT_CACHE_KEY);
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
    public void deleteItem(String id) {
        SysDictItem item = dictItemMapper.selectById(id);
        if (item == null) {
            return;
        }
        recycleService.moveToRecycle("sys_dict_item", item.getId(), item.getItemText(), item.getOrgId(),
                IdUtils.simpleUuid(), item);
        dictItemMapper.deleteById(id);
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
