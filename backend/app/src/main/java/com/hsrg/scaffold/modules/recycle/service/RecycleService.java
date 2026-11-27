package com.hsrg.scaffold.modules.recycle.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.scaffold.modules.recycle.entity.SysRecycleArchive;
import com.hsrg.scaffold.modules.recycle.entity.SysRecycleBin;

import java.util.List;

public interface RecycleService {

    /**
     * Register a soft-deleted record into the recycle bin.
     */
    String moveToRecycle(String tableName, String recordId, String recordName,
                         String orgId, String cascadeGroup, Object snapshot);

    IPage<SysRecycleBin> list(Page<SysRecycleBin> page, String tableName, String orgId, Integer status);

    void restore(List<String> ids, String cascadeGroup);

    /**
     * Force archive + physical delete (super-admin purge).
     */
    void purge(List<String> ids);

    int archiveExpired();

    IPage<SysRecycleArchive> listArchive(Page<SysRecycleArchive> page, String tableName, String orgId);

    void restoreFromArchive(List<String> ids, String cascadeGroup);
}
