package com.hsrg.system.modules.logicmenu.service;

import com.hsrg.system.modules.logicmenu.dto.LogicDataDtos.BatchRequest;
import com.hsrg.system.modules.logicmenu.dto.LogicDataDtos.DataListRequest;
import com.hsrg.system.modules.logicmenu.dto.LogicDataDtos.DataListVO;
import com.hsrg.system.modules.logicmenu.dto.LogicDataDtos.KeyRequest;
import com.hsrg.system.modules.logicmenu.dto.LogicDataDtos.RowRequest;

import java.util.List;
import java.util.Map;

/** 逻辑菜单通用数据服务（动态 SQL CRUD）。 */
public interface LogicDataService {

    /** 分页查询 */
    DataListVO list(DataListRequest req);

    /** 按主键查一条 */
    Map<String, Object> getById(KeyRequest req);

    /** 新增 */
    void add(RowRequest req);

    /** 编辑 */
    void edit(RowRequest req);

    /** 删除 */
    void delete(KeyRequest req);

    /** 批量删除 */
    void deleteBatch(BatchRequest req);

    /** 关联下拉选项：拉某关联配置的 key/display 对 */
    List<Map<String, Object>> relationOptions(String code, String columnName, String keyword);
}
