package com.hsrg.system.modules.biz.patient.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.system.common.exception.BizException;
import com.hsrg.system.common.utils.IdUtils;
import com.hsrg.system.modules.biz.patient.entity.HsPatient;
import com.hsrg.system.modules.biz.patient.mapper.HsPatientMapper;
import com.hsrg.system.modules.biz.patient.service.PatientService;
import com.hsrg.system.modules.recycle.service.RecycleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final HsPatientMapper patientMapper;
    private final RecycleService recycleService;

    @Override
    public IPage<HsPatient> list(Page<HsPatient> page, String patientType, String keyword) {
        return patientMapper.selectPage(page, new LambdaQueryWrapper<HsPatient>()
                .eq(StringUtils.hasText(patientType), HsPatient::getPatientType, patientType)
                .and(StringUtils.hasText(keyword), w -> w
                        .like(HsPatient::getName, keyword)
                        .or().like(HsPatient::getMedicalNo, keyword)
                        .or().like(HsPatient::getDept, keyword))
                .orderByDesc(HsPatient::getCreateTime));
    }

    @Override
    public HsPatient getById(String id) {
        return patientMapper.selectById(id);
    }

    @Override
    public void add(HsPatient patient) {
        if (!StringUtils.hasText(patient.getName())) {
            throw new BizException("姓名不能为空");
        }
        if (!StringUtils.hasText(patient.getPatientType())) {
            throw new BizException("患者类型不能为空");
        }
        patient.setId(IdUtils.simpleUuid());
        if (patient.getDelFlag() == null) {
            patient.setDelFlag(0);
        }
        patientMapper.insert(patient);
    }

    @Override
    public void edit(HsPatient patient) {
        if (!StringUtils.hasText(patient.getId())) {
            throw new BizException("患者 ID 不能为空");
        }
        patientMapper.updateById(patient);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String id) {
        HsPatient patient = patientMapper.selectById(id);
        if (patient == null) {
            return;
        }
        String group = IdUtils.simpleUuid();
        recycleService.moveToRecycle("hs_patient", patient.getId(), patient.getName(), null, group, patient);
        patientMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (String id : ids) {
            delete(id);
        }
    }
}
