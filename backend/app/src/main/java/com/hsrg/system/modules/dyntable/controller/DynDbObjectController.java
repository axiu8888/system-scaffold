package com.hsrg.system.modules.dyntable.controller;

import com.hsrg.spring.aop.web.AopWebPointCut;
import com.hsrg.system.common.result.R;
import com.hsrg.system.modules.dyntable.dto.DynDbObjectDtos.FunctionOpRequest;
import com.hsrg.system.modules.dyntable.dto.DynDbObjectDtos.FunctionSaveRequest;
import com.hsrg.system.modules.dyntable.dto.DynDbObjectDtos.ViewOpRequest;
import com.hsrg.system.modules.dyntable.dto.DynDbObjectDtos.ViewSaveRequest;
import com.hsrg.system.modules.dyntable.service.DynDbObjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 数据库视图（普通/物化）与函数管理接口。 */
@Tag(name = "数据库视图与函数管理", description = "浏览、创建、刷新与删除视图/物化视图及受限只读 SQL 函数")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/sys/dyntable")
@RequiredArgsConstructor
public class DynDbObjectController {

    private final DynDbObjectService dynDbObjectService;

    // ============ 视图 / 物化视图 ============

    @Operation(summary = "查询视图列表", description = "列出普通视图与物化视图；kind 可筛选 VIEW / MATERIALIZED_VIEW")
    @GetMapping("/views")
    public R<?> views(
            @Parameter(description = "schema 名称") @RequestParam String schema,
            @Parameter(description = "视图名关键字") @RequestParam(required = false) String keyword,
            @Parameter(description = "视图类型：VIEW / MATERIALIZED_VIEW") @RequestParam(required = false) String kind) {
        return R.ok(dynDbObjectService.listViews(schema, keyword, kind));
    }

    @Operation(summary = "预览视图 SQL", description = "生成创建/替换视图 DDL 与回滚 SQL，不执行")
    @PostMapping("/view/preview")
    public R<?> previewSaveView(@RequestBody ViewSaveRequest req) {
        return R.ok(dynDbObjectService.previewSaveView(req));
    }

    @Operation(summary = "创建/替换视图", description = "校验后执行 CREATE [MATERIALIZED] VIEW DDL")
    @PostMapping("/view")
    public R<?> saveView(@RequestBody ViewSaveRequest req) {
        dynDbObjectService.saveView(req);
        return R.ok();
    }

    @Operation(summary = "刷新物化视图", description = "执行 REFRESH MATERIALIZED VIEW [CONCURRENTLY]")
    @PostMapping("/view/refresh")
    public R<?> refreshView(@RequestBody ViewOpRequest req) {
        dynDbObjectService.refreshView(req);
        return R.ok();
    }

    @Operation(summary = "预览删除视图", description = "生成 DROP VIEW / DROP MATERIALIZED VIEW 与反推回滚 SQL，不执行")
    @PostMapping("/view/drop/preview")
    public R<?> previewDropView(@RequestBody ViewOpRequest req) {
        return R.ok(dynDbObjectService.previewDropView(req));
    }

    @Operation(summary = "删除视图", description = "不带 CASCADE，存在依赖时会失败")
    @DeleteMapping("/view")
    public R<?> dropView(@RequestBody ViewOpRequest req) {
        dynDbObjectService.dropView(req);
        return R.ok();
    }

    // ============ 函数 ============

    @Operation(summary = "查询函数列表", description = "按 schema 列出函数及其参数签名、语言和定义")
    @GetMapping("/functions")
    public R<?> functions(
            @Parameter(description = "schema 名称") @RequestParam String schema,
            @Parameter(description = "函数名关键字") @RequestParam(required = false) String keyword) {
        return R.ok(dynDbObjectService.listFunctions(schema, keyword));
    }

    @Operation(summary = "预览函数 SQL", description = "生成 CREATE FUNCTION DDL 与回滚 SQL，不执行")
    @PostMapping("/function/preview")
    public R<?> previewSaveFunction(@RequestBody FunctionSaveRequest req) {
        return R.ok(dynDbObjectService.previewSaveFunction(req));
    }

    @Operation(summary = "创建函数", description = "仅允许 LANGUAGE sql + STABLE/IMMUTABLE + 单条只读 SELECT")
    @PostMapping("/function")
    public R<?> saveFunction(@RequestBody FunctionSaveRequest req) {
        dynDbObjectService.saveFunction(req);
        return R.ok();
    }

    @Operation(summary = "预览删除函数", description = "生成 DROP FUNCTION 与反推回滚 SQL，不执行")
    @PostMapping("/function/drop/preview")
    public R<?> previewDropFunction(@RequestBody FunctionOpRequest req) {
        return R.ok(dynDbObjectService.previewDropFunction(req));
    }

    @Operation(summary = "删除函数", description = "按完整参数签名删除函数，不带 CASCADE")
    @DeleteMapping("/function")
    public R<?> dropFunction(@RequestBody FunctionOpRequest req) {
        dynDbObjectService.dropFunction(req);
        return R.ok();
    }
}
