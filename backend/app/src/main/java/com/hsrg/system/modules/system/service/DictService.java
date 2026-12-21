package com.hsrg.system.modules.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.system.modules.system.dto.DictItemsVO;
import com.hsrg.system.modules.system.entity.SysDict;
import com.hsrg.system.modules.system.entity.SysDictItem;

import java.util.List;
import java.util.Map;

public interface DictService {

    IPage<SysDict> list(Page<SysDict> page, String dictName, String dictCode);

    void add(SysDict dict);

    void edit(SysDict dict);

    /** 启用/停用字典，false 后该字典所有项不再进入缓存 */
    void changeDictStatus(String id, Integer status);

    void delete(String id);

    void deleteBatch(List<String> ids);

    /**
     * 字典项 + 默认项信息。
     * 默认项由 sys_dict.default_item_id 指定，是否生效由 sys_dict.use_default 决定。
     */
    DictItemsVO getDictItems(String dictCode);

    /**
     * 设置字典的默认项与「启用默认项」开关。
     *
     * @param dictId        字典 ID
     * @param defaultItemId 默认字典项 ID；为空表示只开关默认项、不指定具体项
     * @param useDefault    是否启用默认项
     */
    void setDefault(String dictId, String defaultItemId, Boolean useDefault);

    Map<String, List<SysDictItem>> queryAllDictItems();

    String getDictText(String dictCode, String key);

    void refreshCache();

    IPage<SysDictItem> itemList(Page<SysDictItem> page, String dictId, String itemText);

    void addItem(SysDictItem item);

    void editItem(SysDictItem item);

    /** 启用/停用字典项 */
    void changeItemStatus(String id, Integer status);

    void deleteItem(String id);

    void deleteItemBatch(List<String> ids);

    boolean dictItemCheck(String dictId, String itemValue, String id);

    /** 当前用户是否可维护公共字典项（超管或 ROLE_ADMIN 角色），供前端控制只读 */
    boolean canManagePublic();
}
