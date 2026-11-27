package com.hsrg.scaffold.modules.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hsrg.scaffold.modules.system.entity.SysDict;
import com.hsrg.scaffold.modules.system.entity.SysDictItem;

import java.util.List;
import java.util.Map;

public interface SysDictService extends IService<SysDict> {

    IPage<SysDict> queryPage(Page<SysDict> page, String dictName, String dictCode);

    void addDict(SysDict dict);

    void editDict(SysDict dict);

    void deleteDict(String id);

    void deleteBatch(String ids);

    List<SysDictItem> getDictItems(String dictCode);

    Map<String, List<SysDictItem>> queryAllDictItems();

    void refleshCache();
}
