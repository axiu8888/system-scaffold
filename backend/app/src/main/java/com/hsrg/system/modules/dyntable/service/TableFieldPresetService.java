package com.hsrg.system.modules.dyntable.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.TableFieldPresetVO;
import com.hsrg.system.modules.dyntable.entity.TableFieldPreset;

import java.util.List;

/** 建表预设字段配置服务。 */
public interface TableFieldPresetService {

    /** 分页查询配置 */
    IPage<TableFieldPreset> list(Page<TableFieldPreset> page, String keyword);

    /** 新增配置 */
    void add(TableFieldPreset preset);

    /** 编辑配置 */
    void edit(TableFieldPreset preset);

    /** 删除（逻辑删除） */
    void delete(String id);

    /** 启用/停用 */
    void changeStatus(String id, Integer status);

    /** 建表弹窗用：返回启用的预设字段（VO），按 sort_no 排序 */
    List<TableFieldPresetVO> listEnabledForCreate();
}
