package com.hsrg.system.modules.logicmenu.controller;

import com.hsrg.spring.aop.web.AopWebPointCut;
import com.hsrg.system.common.result.R;
import com.hsrg.system.modules.logicmenu.dto.LogicDataDtos.BatchRequest;
import com.hsrg.system.modules.logicmenu.dto.LogicDataDtos.DataListRequest;
import com.hsrg.system.modules.logicmenu.dto.LogicDataDtos.KeyRequest;
import com.hsrg.system.modules.logicmenu.dto.LogicDataDtos.RowRequest;
import com.hsrg.system.modules.logicmenu.service.LogicDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 逻辑菜单通用数据接口（运行期动态表 CRUD）。 */
@Tag(name = "逻辑菜单-数据", description = "配置驱动的通用 CRUD 数据接口")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/sys/logicData")
@RequiredArgsConstructor
public class LogicDataController {

    private final LogicDataService dataService;

    @Operation(summary = "分页查询")
    @PostMapping("/list")
    public R<?> list(@RequestBody DataListRequest req) {
        return R.ok(dataService.list(req));
    }

    @Operation(summary = "按主键查询")
    @PostMapping("/get")
    public R<?> get(@RequestBody KeyRequest req) {
        return R.ok(dataService.getById(req));
    }

    @Operation(summary = "新增")
    @PostMapping("/add")
    public R<?> add(@RequestBody RowRequest req) {
        dataService.add(req);
        return R.ok();
    }

    @Operation(summary = "编辑")
    @PutMapping("/edit")
    public R<?> edit(@RequestBody RowRequest req) {
        dataService.edit(req);
        return R.ok();
    }

    @Operation(summary = "删除")
    @DeleteMapping("/delete")
    public R<?> delete(@RequestBody KeyRequest req) {
        dataService.delete(req);
        return R.ok();
    }

    @Operation(summary = "批量删除")
    @DeleteMapping("/deleteBatch")
    public R<?> deleteBatch(@RequestBody BatchRequest req) {
        dataService.deleteBatch(req);
        return R.ok();
    }

    @Operation(summary = "关联字段下拉选项")
    @GetMapping("/relationOptions")
    public R<?> relationOptions(@RequestParam String code, @RequestParam String columnName,
                                @RequestParam(required = false) String keyword) {
        return R.ok(dataService.relationOptions(code, columnName, keyword));
    }
}
