package com.hsrg.system.modules.dyntable.controller;

import com.hsrg.spring.aop.web.AopWebPointCut;
import com.hsrg.system.common.result.R;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.AlterTableRequest;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.CreateTableRequest;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.ParseSqlRequest;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.SchemaCreateRequest;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.SchemaVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.SqlPreviewVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.TableDetailVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.TableOpRequest;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.TableVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.TypeOptionVO;
import com.hsrg.system.modules.dyntable.service.DynTableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "数据表管理", description = "浏览 schema/表结构、预览并创建/编辑动态数据表")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/sys/dyntable")
@RequiredArgsConstructor
public class DynTableController {

    private final DynTableService dynTableService;

    // ============ 只读 ============

    @Operation(summary = "schema 列表", description = "来自数据库实际 schema，附带表数量与是否可编辑（受保护 schema 只读）")
    @GetMapping("/schemas")
    public R<?> schemas() {
        return R.ok(dynTableService.listSchemas());
    }

    @Operation(summary = "查询表列表", description = "按 schema 列出数据表，可按表名关键字过滤（输入即查询）")
    @GetMapping("/tables")
    public R<?> tables(
            @Parameter(description = "schema 名称") @RequestParam String schema,
            @Parameter(description = "表名关键字") @RequestParam(required = false) String keyword) {
        List<TableVO> list = dynTableService.listTables(schema, keyword);
        return R.ok(list);
    }

    @Operation(summary = "查看表详情", description = "返回字段、索引与根据当前结构反推的建表 SQL")
    @GetMapping("/detail")
    public R<?> detail(
            @Parameter(description = "schema 名称") @RequestParam String schema,
            @Parameter(description = "表名") @RequestParam String table) {
        TableDetailVO detail = dynTableService.getTableDetail(schema, table);
        return R.ok(detail);
    }

    @Operation(summary = "可选字段类型", description = "新建/编辑字段时的类型下拉选项")
    @GetMapping("/column-types")
    public R<?> columnTypes() {
        List<TypeOptionVO> list = dynTableService.listColumnTypes();
        return R.ok(list);
    }

    // ============ 写操作 ============

    @Operation(summary = "新建 schema", description = "创建一个新的 schema，创建后即可在其中建表")
    @PostMapping("/schema")
    public R<?> createSchema(@RequestBody SchemaCreateRequest req) {
        dynTableService.createSchema(req.getName());
        return R.ok();
    }

    @Operation(summary = "解析建表 SQL", description = "解析粘贴的 CREATE TABLE + COMMENT 语句为表单结构，不执行任何 DDL")
    @PostMapping("/table/parse")
    public R<?> parseCreateTable(@RequestBody ParseSqlRequest req) {
        return R.ok(dynTableService.parseCreateSql(req.getSql()));
    }

    @Operation(summary = "预览建表 SQL", description = "生成建表 DDL 与回滚 SQL，不执行")
    @PostMapping("/table/preview")
    public R<?> previewCreateTable(@RequestBody CreateTableRequest req) {
        return R.ok(dynTableService.previewCreateTable(req));
    }

    @Operation(summary = "创建表", description = "校验后执行建表 DDL")
    @PostMapping("/table")
    public R<?> createTable(@RequestBody CreateTableRequest req) {
        dynTableService.createTable(req);
        return R.ok();
    }

    @Operation(summary = "预览改表 SQL", description = "生成加/删字段、加/删索引、改注释的 DDL 与回滚 SQL，不执行")
    @PostMapping("/table/alter/preview")
    public R<?> previewAlterTable(@RequestBody AlterTableRequest req) {
        return R.ok(dynTableService.previewAlterTable(req));
    }

    @Operation(summary = "编辑表", description = "校验后在事务内执行改表 DDL")
    @PutMapping("/table")
    public R<?> alterTable(@RequestBody AlterTableRequest req) {
        dynTableService.alterTable(req);
        return R.ok();
    }

    @Operation(summary = "预览删除表", description = "生成 DROP TABLE 与反推的回滚建表 SQL，不执行")
    @PostMapping("/table/drop/preview")
    public R<?> previewDropTable(@RequestBody TableOpRequest req) {
        return R.ok(dynTableService.previewDropTable(req));
    }

    @Operation(summary = "删除表", description = "危险操作：校验后在事务内删除表")
    @DeleteMapping("/table")
    public R<?> dropTable(@RequestBody TableOpRequest req) {
        dynTableService.dropTable(req);
        return R.ok();
    }

    @Operation(summary = "预览表改名", description = "生成 RENAME TABLE 与回滚 SQL，不执行")
    @PostMapping("/table/rename/preview")
    public R<?> previewRenameTable(@RequestBody TableOpRequest req) {
        return R.ok(dynTableService.previewRenameTable(req));
    }

    @Operation(summary = "表改名", description = "校验后在事务内执行改名 DDL")
    @PutMapping("/table/rename")
    public R<?> renameTable(@RequestBody TableOpRequest req) {
        dynTableService.renameTable(req);
        return R.ok();
    }
}
