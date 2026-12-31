package com.hsrg.system.modules.dyntable.service;

import com.hsrg.system.modules.dyntable.dto.DynDbObjectDtos.FunctionOpRequest;
import com.hsrg.system.modules.dyntable.dto.DynDbObjectDtos.FunctionSaveRequest;
import com.hsrg.system.modules.dyntable.dto.DynDbObjectDtos.FunctionVO;
import com.hsrg.system.modules.dyntable.dto.DynDbObjectDtos.ViewOpRequest;
import com.hsrg.system.modules.dyntable.dto.DynDbObjectDtos.ViewSaveRequest;
import com.hsrg.system.modules.dyntable.dto.DynDbObjectDtos.ViewVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.SqlPreviewVO;

import java.util.List;

/** 数据库视图（普通/物化）与函数管理服务：复用动态数据表的开关与 schema 权限体系。 */
public interface DynDbObjectService {

    /** 视图 / 物化视图列表；kind 为 VIEW / MATERIALIZED_VIEW / null（全部） */
    List<ViewVO> listViews(String schema, String keyword, String kind);

    /** 预览创建/替换视图 SQL */
    SqlPreviewVO previewSaveView(ViewSaveRequest req);

    /** 创建/替换视图 */
    void saveView(ViewSaveRequest req);

    /** 刷新物化视图 */
    void refreshView(ViewOpRequest req);

    /** 预览删除视图 */
    SqlPreviewVO previewDropView(ViewOpRequest req);

    /** 删除视图 */
    void dropView(ViewOpRequest req);

    /** 函数列表 */
    List<FunctionVO> listFunctions(String schema, String keyword);

    /** 预览创建函数 SQL */
    SqlPreviewVO previewSaveFunction(FunctionSaveRequest req);

    /** 创建函数 */
    void saveFunction(FunctionSaveRequest req);

    /** 预览删除函数 */
    SqlPreviewVO previewDropFunction(FunctionOpRequest req);

    /** 删除函数 */
    void dropFunction(FunctionOpRequest req);
}
