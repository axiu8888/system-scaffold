package com.hsrg.system.modules.biz.patient.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.system.common.result.R;
import com.hsrg.system.modules.biz.patient.entity.HsPatient;
import com.hsrg.system.modules.biz.patient.service.PatientService;
import com.hsrg.spring.aop.web.AopWebPointCut;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

@Tag(name = "患者管理", description = "住院/出院/门诊患者的增删改查")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/biz/patient")
@RequiredArgsConstructor
public class HsPatientController {

    private final PatientService patientService;

    @Operation(summary = "分页查询患者", description = "按患者类型与关键词筛选")
    @GetMapping("/list")
    public R<?> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") long pageNo,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") long pageSize,
            @Parameter(description = "患者类型：inpatient/outpatient/clinic") @RequestParam(required = false) String patientType,
            @Parameter(description = "姓名/病历号/科室关键词") @RequestParam(required = false) String keyword) {
        return R.ok(patientService.list(new Page<>(pageNo, pageSize), patientType, keyword));
    }

    @Operation(summary = "按 ID 查询患者")
    @GetMapping("/queryById")
    public R<?> queryById(@Parameter(description = "患者 ID") @RequestParam String id) {
        return R.ok(patientService.getById(id));
    }

    @Operation(summary = "新增患者")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "患者实体")
    @PostMapping("/add")
    public R<?> add(@RequestBody HsPatient patient) {
        patientService.add(patient);
        return R.ok("添加成功", null);
    }

    @Operation(summary = "编辑患者")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "患者实体（含 id）")
    @PutMapping("/edit")
    public R<?> edit(@RequestBody HsPatient patient) {
        patientService.edit(patient);
        return R.ok("编辑成功", null);
    }

    @Operation(summary = "删除患者")
    @DeleteMapping("/delete")
    public R<?> delete(@Parameter(description = "患者 ID") @RequestParam String id) {
        patientService.delete(id);
        return R.ok("删除成功", null);
    }

    @Operation(summary = "批量删除患者", description = "按逗号分隔 ID 批量删除")
    @DeleteMapping("/deleteBatch")
    public R<?> deleteBatch(@Parameter(description = "患者 ID，多个用逗号分隔") @RequestParam String ids) {
        patientService.deleteBatch(Arrays.asList(ids.split(",")));
        return R.ok("批量删除成功", null);
    }
}
