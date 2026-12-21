package com.hsrg.system.modules.logicmenu.controller;

import com.hsrg.spring.aop.web.AopWebPointCut;
import com.hsrg.system.common.exception.BizException;
import com.hsrg.system.common.result.R;
import com.hsrg.system.common.utils.SecurityUtils;
import com.hsrg.system.config.DynTableProperties;
import com.hsrg.system.modules.logicmenu.dto.LogicMenuConfigVO;
import com.hsrg.system.modules.logicmenu.generator.ValueGeneratorRegistry;
import com.hsrg.system.modules.logicmenu.generator.ButtonActionRegistry;
import com.hsrg.system.modules.logicmenu.service.LogicMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 逻辑菜单「数据配置」接口。
 * 菜单本体（名称/父级/排序/授权）由「菜单管理」/sys/permission 维护；
 * 本接口由菜单管理页在保存/编辑 logic 类型菜单时联动调用。
 */
@Tag(name = "逻辑菜单数据配置", description = "配置驱动的通用 CRUD 列表数据配置")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/sys/logicMenu")
@RequiredArgsConstructor
public class LogicMenuController {

    private final LogicMenuService logicMenuService;
    private final DynTableProperties dyntableProperties;

    @Operation(summary = "按菜单ID取数据配置")
    @GetMapping("/configByMenuId")
    public R<?> getByMenuId(@RequestParam String menuId) {
        return R.ok(logicMenuService.getByMenuId(menuId));
    }

    @Operation(summary = "保存数据配置（菜单管理页联动调用）")
    @PostMapping("/configByMenuId")
    public R<?> saveByMenuId(@RequestBody LogicMenuConfigVO config) {
        logicMenuService.saveByMenuId(config);
        return R.ok();
    }

    @Operation(summary = "按编码取启用配置（通用数据渲染页用）")
    @GetMapping("/configByCode")
    public R<?> getConfigByCode(@RequestParam String code) {
        return R.ok(logicMenuService.getConfigByCode(code));
    }

    @Operation(summary = "值生成函数列表（插件注册表，供配置下拉动态拉取）")
    @GetMapping("/valueGenerators")
    public R<?> valueGenerators() {
        return R.ok(ValueGeneratorRegistry.listOptions());
    }

    @Operation(summary = "自定义按钮动作列表（插件注册表，供配置下拉动态拉取）")
    @GetMapping("/buttonActions")
    public R<?> buttonActions() {
        return R.ok(ButtonActionRegistry.listOptions());
    }

    @Operation(summary = "public 数据源开关状态")
    @GetMapping("/publicSource")
    public R<?> publicSource() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("enabled", dyntableProperties.isAllowPublicAsSource());
        m.put("canToggle", SecurityUtils.isSuperAdmin());
        return R.ok(m);
    }

    @Operation(summary = "切换 public 数据源开关（仅超管）")
    @PutMapping("/publicSource")
    public R<?> togglePublicSource(@RequestParam boolean enabled) {
        if (!SecurityUtils.isSuperAdmin()) {
            throw new BizException("仅超级管理员可切换 public 数据源开关");
        }
        dyntableProperties.setAllowPublicAsSource(enabled);
        return R.ok();
    }
}
