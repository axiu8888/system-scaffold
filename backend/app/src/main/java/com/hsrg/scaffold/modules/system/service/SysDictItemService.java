package com.hsrg.scaffold.modules.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hsrg.scaffold.modules.system.entity.SysDictItem;

public interface SysDictItemService extends IService<SysDictItem> {

    IPage<SysDictItem> queryPage(Page<SysDictItem> page, String dictId, String itemText);

    void addItem(SysDictItem item);

    void editItem(SysDictItem item);

    void deleteItem(String id);

    void deleteBatch(String ids);
}
