package com.hsrg.system.modules.dyntable.service;

import com.hsrg.system.modules.dyntable.dto.DynTableDtos.AlterTableRequest;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.CreateTableRequest;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.ParsedTableVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.SchemaVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.SqlPreviewVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.TableOpRequest;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.TableDetailVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.TableVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.TypeOptionVO;

import java.util.List;

/** 动态数据表服务：业务编排、权限与标识符校验，具体元数据与 DDL 委托方言实现。 */
public interface DynTableService {

    // ---- 只读 ----

    /** 全部 schema（含可编辑标记） */
    List<SchemaVO> listSchemas();

    /** 指定 schema 下的表，keyword 为空则返回全部 */
    List<TableVO> listTables(String schema, String keyword);

    /** 表详情（字段 + 索引 + 可拷贝建表 SQL） */
    TableDetailVO getTableDetail(String schema, String table);

    /** 可选字段类型下拉 */
    List<TypeOptionVO> listColumnTypes();

    /** 解析粘贴的建表 SQL（不执行），结果可直接回填表单 */
    ParsedTableVO parseCreateSql(String sql);

    // ---- 写操作 ----

    /** 新建 schema */
    void createSchema(String name);

    /** 预览建表 SQL（不执行） */
    SqlPreviewVO previewCreateTable(CreateTableRequest req);

    /** 创建表 */
    void createTable(CreateTableRequest req);

    /** 预览改表 SQL（不执行） */
    SqlPreviewVO previewAlterTable(AlterTableRequest req);

    /** 编辑表结构 */
    void alterTable(AlterTableRequest req);

    /** 预览删除表（含反推的回滚建表 SQL） */
    SqlPreviewVO previewDropTable(TableOpRequest req);

    /** 删除表（危险操作） */
    void dropTable(TableOpRequest req);

    /** 预览表改名 */
    SqlPreviewVO previewRenameTable(TableOpRequest req);

    /** 表改名 */
    void renameTable(TableOpRequest req);
}
