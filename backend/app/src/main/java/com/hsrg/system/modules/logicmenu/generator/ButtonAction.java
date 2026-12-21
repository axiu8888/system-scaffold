package com.hsrg.system.modules.logicmenu.generator;

import java.util.List;
import java.util.Map;

/**
 * 逻辑菜单「自定义按钮动作」插件接口。
 *
 * <p>实现该接口并注册到 {@link ButtonActionRegistry} 即可扩展一种按钮动作。
 * 插件只定义元数据（标识/名称/适用位置/参数定义），实际行为由前端同 key 的 handler 执行；
 * 需要后端处理的动作可在 params 中配接口路径，由前端 handler 调用。</p>
 */
public interface ButtonAction {

    /** 唯一标识（存入按钮配置的 action 字段，前端据此找 handler） */
    String key();

    /** 界面显示名称（配置下拉里显示） */
    String label();

    /**
     * 适用位置：toolbar=仅页面工具栏；row=仅行内操作列；both=都可以
     */
    default String scope() {
        return "both";
    }

    /**
     * 参数定义列表（供配置界面动态渲染参数表单）。
     * 每项：{name, label, type(input/select/textarea), required, defaultValue, options?}
     */
    default List<Map<String, Object>> params() {
        return List.of();
    }
}
