package com.hsrg.scaffold.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hsrg.scaffold.common.exception.BizException;
import com.hsrg.scaffold.modules.recycle.service.RecycleService;
import com.hsrg.scaffold.modules.system.entity.SysDictItem;
import com.hsrg.scaffold.modules.system.mapper.SysDictItemMapper;
import com.hsrg.scaffold.modules.system.service.SysDictItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class SysDictItemServiceImpl extends ServiceImpl<SysDictItemMapper, SysDictItem> implements SysDictItemService {

    private final RecycleService recycleService;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public IPage<SysDictItem> queryPage(Page<SysDictItem> page, String dictId, String itemText) {
        return this.page(page, new LambdaQueryWrapper<SysDictItem>()
                .eq(StringUtils.hasText(dictId), SysDictItem::getDictId, dictId)
                .like(StringUtils.hasText(itemText), SysDictItem::getItemText, itemText)
                .orderByAsc(SysDictItem::getSortOrder));
    }

    @Override
    public void addItem(SysDictItem item) {
        if (!StringUtils.hasText(item.getDictId())) {
            throw new BizException("字典ID不能为空");
        }
        if (item.getStatus() == null) {
            item.setStatus(1);
        }
        this.save(item);
        clearDictCache();
    }

    @Override
    public void editItem(SysDictItem item) {
        this.updateById(item);
        clearDictCache();
    }

    @Override
    public void deleteItem(String id) {
        SysDictItem item = this.getById(id);
        if (item == null) {
            return;
        }
        this.removeById(id);
        recycleService.moveToRecycle("sys_dict_item", id, item.getItemText(), item.getOrgId(), null, item);
        clearDictCache();
    }

    @Override
    public void deleteBatch(String ids) {
        if (!StringUtils.hasText(ids)) {
            return;
        }
        for (String id : ids.split(",")) {
            if (StringUtils.hasText(id)) {
                deleteItem(id.trim());
            }
        }
    }

    private void clearDictCache() {
        Set<String> keys = stringRedisTemplate.keys("dict:*");
        if (keys != null && !keys.isEmpty()) {
            stringRedisTemplate.delete(keys);
        }
    }
}
