package com.hsrg.scaffold.modules.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.scaffold.modules.system.entity.SysDict;
import com.hsrg.scaffold.modules.system.entity.SysDictItem;

import java.util.List;
import java.util.Map;

public interface DictService {

    IPage<SysDict> list(Page<SysDict> page, String dictName, String dictCode);

    void add(SysDict dict);

    void edit(SysDict dict);

    void delete(String id);

    void deleteBatch(List<String> ids);

    List<SysDictItem> getDictItems(String dictCode);

    Map<String, List<SysDictItem>> queryAllDictItems();

    String getDictText(String dictCode, String key);

    void refreshCache();

    IPage<SysDictItem> itemList(Page<SysDictItem> page, String dictId, String itemText);

    void addItem(SysDictItem item);

    void editItem(SysDictItem item);

    void deleteItem(String id);

    void deleteItemBatch(List<String> ids);

    boolean dictItemCheck(String dictId, String itemValue, String id);
}
