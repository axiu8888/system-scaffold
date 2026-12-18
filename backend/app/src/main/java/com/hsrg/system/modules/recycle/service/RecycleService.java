package com.hsrg.system.modules.recycle.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.system.modules.recycle.entity.SysRecycleArchive;
import com.hsrg.system.modules.recycle.entity.SysRecycleBin;

import java.util.List;

public interface RecycleService {

    /**
     * Register a soft-deleted record into the recycle bin.
     */
    String moveToRecycle(String tableName, String recordId, String recordName,
                         String orgId, String cascadeGroup, Object snapshot);

    IPage<SysRecycleBin> list(Page<SysRecycleBin> page, String tableName, String orgId, Integer status);

    /** 按级联分组查询同组全部记录（含被列表隐藏的配置子表），供「原始数据快照」查看所有明细 */
    List<SysRecycleBin> listByCascadeGroup(String cascadeGroup, int status);

    void restore(List<String> ids, String cascadeGroup);

    /**
     * Force archive + physical delete (super-admin purge).
     */
    void purge(List<String> ids);

    int archiveExpired();

    IPage<SysRecycleArchive> listArchive(Page<SysRecycleArchive> page, String tableName, String orgId);

    void restoreFromArchive(List<String> ids, String cascadeGroup);
}
