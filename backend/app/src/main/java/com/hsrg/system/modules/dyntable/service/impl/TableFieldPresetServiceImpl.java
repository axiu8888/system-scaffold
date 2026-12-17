package com.hsrg.system.modules.dyntable.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsrg.system.common.exception.BizException;
import com.hsrg.system.common.utils.IdUtils;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.TableFieldPresetVO;
import com.hsrg.system.modules.dyntable.entity.TableFieldPreset;
import com.hsrg.system.modules.dyntable.mapper.TableFieldPresetMapper;
import com.hsrg.system.modules.dyntable.service.TableFieldPresetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** 建表预设字段配置服务实现。 */
@Service
@RequiredArgsConstructor
public class TableFieldPresetServiceImpl implements TableFieldPresetService {

    private static final Pattern IDENTIFIER = Pattern.compile("^[A-Za-z_][A-Za-z0-9_]*$");
    private static final Set<String> ALLOWED_TYPES = Set.of(
            "varchar", "char", "text", "int2", "int4", "int8", "numeric",
            "bool", "date", "timestamp", "timestamptz", "jsonb", "uuid");

    private final TableFieldPresetMapper mapper;

    @Override
    public IPage<TableFieldPreset> list(Page<TableFieldPreset> page, String keyword) {
        return mapper.selectPage(page, new LambdaQueryWrapper<TableFieldPreset>()
                .and(StringUtils.hasText(keyword), w -> w
                        .like(TableFieldPreset::getColumnName, keyword)
                        .or().like(TableFieldPreset::getComment, keyword))
                .orderByAsc(TableFieldPreset::getSortNo)
                .orderByAsc(TableFieldPreset::getCreateTime));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(TableFieldPreset preset) {
        validate(preset);
        Long count = mapper.selectCount(new LambdaQueryWrapper<TableFieldPreset>()
                .eq(TableFieldPreset::getColumnName, preset.getColumnName().trim()));
        if (count != null && count > 0) {
            throw new BizException("字段名已存在：" + preset.getColumnName());
        }
        preset.setId(IdUtils.simpleUuid());
        normalize(preset);
        if (preset.getStatus() == null) preset.setStatus(1);
        if (preset.getSortNo() == null) preset.setSortNo(0);
        mapper.insert(preset);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void edit(TableFieldPreset preset) {
        validate(preset);
        if (!StringUtils.hasText(preset.getId())) {
            throw new BizException("ID 不能为空");
        }
        Long count = mapper.selectCount(new LambdaQueryWrapper<TableFieldPreset>()
                .eq(TableFieldPreset::getColumnName, preset.getColumnName().trim())
                .ne(TableFieldPreset::getId, preset.getId()));
        if (count != null && count > 0) {
            throw new BizException("字段名已存在：" + preset.getColumnName());
        }
        normalize(preset);
        mapper.updateById(preset);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String id) {
        mapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(String id, Integer status) {
        TableFieldPreset preset = new TableFieldPreset();
        preset.setId(id);
        preset.setStatus(status == null ? 0 : status);
        mapper.updateById(preset);
    }

    @Override
    public List<TableFieldPresetVO> listEnabledForCreate() {
        List<TableFieldPreset> presets = mapper.selectList(new LambdaQueryWrapper<TableFieldPreset>()
                .eq(TableFieldPreset::getStatus, 1)
                .orderByAsc(TableFieldPreset::getSortNo)
                .orderByAsc(TableFieldPreset::getCreateTime));
        return presets.stream().map(p -> TableFieldPresetVO.builder()
                .columnName(p.getColumnName())
                .dataType(p.getDataType())
                .length(p.getLength())
                .precision(p.getPrecision())
                .scale(p.getScale())
                .nullable(Boolean.TRUE.equals(p.getNullable()))
                .defaultValue(p.getDefaultValue())
                .comment(p.getComment())
                .defaultSelected(Boolean.TRUE.equals(p.getDefaultSelected()))
                .build()).toList();
    }

    private void normalize(TableFieldPreset p) {
        if (p.getColumnName() != null) p.setColumnName(p.getColumnName().trim().toLowerCase(Locale.ROOT));
        if (p.getDataType() != null) p.setDataType(p.getDataType().trim().toLowerCase(Locale.ROOT));
        if (p.getDefaultSelected() == null) p.setDefaultSelected(false);
        if (p.getNullable() == null) p.setNullable(true);
    }

    private void validate(TableFieldPreset p) {
        if (p == null || !StringUtils.hasText(p.getColumnName())) {
            throw new BizException("字段名不能为空");
        }
        String name = p.getColumnName().trim();
        if (name.length() > 63 || !IDENTIFIER.matcher(name).matches()) {
            throw new BizException("字段名不合法：只允许字母、数字、下划线，且以字母或下划线开头，最长 63 字符");
        }
        if (!StringUtils.hasText(p.getDataType())) {
            throw new BizException("字段类型不能为空");
        }
        String type = p.getDataType().trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED_TYPES.contains(type)) {
            throw new BizException("不支持的字段类型：" + p.getDataType());
        }
        if (("varchar".equals(type) || "char".equals(type)) && p.getLength() != null
                && (p.getLength() < 1 || p.getLength() > 10000)) {
            throw new BizException("字段长度须在 1~10000 之间");
        }
        if (StringUtils.hasText(p.getDefaultValue())) {
            String def = p.getDefaultValue();
            if (def.contains(";") || def.contains("--") || def.contains("/*")) {
                throw new BizException("默认值包含非法字符");
            }
        }
    }
}
