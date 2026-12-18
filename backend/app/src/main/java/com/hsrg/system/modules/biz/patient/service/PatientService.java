package com.hsrg.system.modules.biz.patient.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.system.modules.biz.patient.entity.HsPatient;

import java.util.List;

public interface PatientService {

    /** 分页查询，patientType 为空时查全部类型 */
    IPage<HsPatient> list(Page<HsPatient> page, String patientType, String keyword);

    HsPatient getById(String id);

    void add(HsPatient patient);

    void edit(HsPatient patient);

    void delete(String id);

    void deleteBatch(List<String> ids);
}
