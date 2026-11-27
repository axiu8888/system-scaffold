package com.hsrg.scaffold.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hsrg.scaffold.common.exception.BizException;
import com.hsrg.scaffold.modules.recycle.service.RecycleService;
import com.hsrg.scaffold.modules.system.entity.SysDict;
import com.hsrg.scaffold.modules.system.entity.SysDictItem;
import com.hsrg.scaffold.modules.system.mapper.SysDictItemMapper;
import com.hsrg.scaffold.modules.system.mapper.SysDictMapper;
import com.hsrg.scaffold.modules.system.service.SysDictService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysDictServiceImpl extends ServiceImpl<SysDictMapper, SysDict> implements SysDictService {

    private final SysDictItemMapper dictItemMapper;
    private final RecycleService recycleService;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public IPage<SysDict> queryPage(Page<SysDict> page, String dictName, String dictCode) {
        return this.page(page, new LambdaQueryWrapper<SysDict>()
                .like(StringUtils.hasText(dictName), SysDict::getDictName, dictName)
                .like(StringUtils.hasText(dictCode), SysDict::getDictCode, dictCode)
                .orderByDesc(SysDict::getCreateTime));
    }

    @Override
    public void addDict(SysDict dict) {
        if (!StringUtils.hasText(dict.getDictCode())) {
            throw new BizException("字典编码不能为空");
        }
        Long cnt = this.count(new LambdaQueryWrapper<SysDict>().eq(SysDict::getDictCode, dict.getDictCode()));
        if (cnt != null && cnt > 0) {
            throw new BizException("字典编码已存在");
        }
        this.save(dict);
        refleshCache();
    }

    @Override
    public void editDict(SysDict dict) {
        this.updateById(dict);
        refleshCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDict(String id) {
        SysDict dict = this.getById(id);
        if (dict == null) {
            return;
        }
        List<SysDictItem> items = dictItemMapper.selectList(new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getDictId, id));
        String cascadeGroup = null;
        for (SysDictItem item : items) {
            dictItemMapper.deleteById(item.getId());
            cascadeGroup = recycleService.moveToRecycle("sys_dict_item", item.getId(), item.getItemText(),
                    item.getOrgId(), cascadeGroup, item);
        }
        this.removeById(id);
        recycleService.moveToRecycle("sys_dict", id, dict.getDictName(), null, cascadeGroup, dict);
        refleshCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(String ids) {
        if (!StringUtils.hasText(ids)) {
            return;
        }
        for (String id : ids.split(",")) {
            if (StringUtils.hasText(id)) {
                deleteDict(id.trim());
            }
        }
    }

    @Override
    public List<SysDictItem> getDictItems(String dictCode) {
        SysDict dict = this.getOne(new LambdaQueryWrapper<SysDict>().eq(SysDict::getDictCode, dictCode));
        if (dict == null) {
            return List.of();
        }
        return dictItemMapper.selectList(new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getDictId, dict.getId())
                .eq(SysDictItem::getStatus, 1)
                .orderByAsc(SysDictItem::getSortOrder));
    }

    @Override
    public Map<String, List<SysDictItem>> queryAllDictItems() {
        List<SysDict> dicts = this.list();
        List<SysDictItem> items = dictItemMapper.selectList(new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getStatus, 1)
                .orderByAsc(SysDictItem::getSortOrder));
        Map<String, String> idCode = dicts.stream()
                .collect(Collectors.toMap(SysDict::getId, SysDict::getDictCode, (a, b) -> a));
        Map<String, List<SysDictItem>> result = new HashMap<>();
        for (SysDictItem item : items) {
            String code = idCode.get(item.getDictId());
            if (code == null) {
                continue;
            }
            result.computeIfAbsent(code, k -> new java.util.ArrayList<>()).add(item);
        }
        return result;
    }

    @Override
    public void refleshCache() {
        Set<String> keys = stringRedisTemplate.keys("dict:*");
        if (keys != null && !keys.isEmpty()) {
            stringRedisTemplate.delete(keys);
        }
    }
}
