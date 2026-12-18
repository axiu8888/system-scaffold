package com.hsrg.system.modules.biz.patient.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hsrg.system.common.base.BaseLogicEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hs_patient")
@Schema(description = "患者")
public class HsPatient extends BaseLogicEntity {

    @Schema(description = "患者类型：inpatient 住院 / outpatient 出院 / clinic 门诊")
    private String patientType;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "性别")
    private String gender;

    @Schema(description = "年龄")
    private Integer age;

    @Schema(description = "病历号")
    private String medicalNo;

    @Schema(description = "科室")
    private String dept;

    @Schema(description = "床位")
    private String bed;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "入院日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate admitDate;

    @Schema(description = "备注")
    private String remark;
}
