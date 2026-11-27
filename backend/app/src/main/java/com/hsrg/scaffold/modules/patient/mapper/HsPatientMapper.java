package com.hsrg.scaffold.modules.patient.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hsrg.scaffold.modules.patient.entity.HsPatient;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HsPatientMapper extends BaseMapper<HsPatient> {
}
