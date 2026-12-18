package com.hsrg.system.modules.logicmenu.generator;

/**
 * 逻辑菜单字段「值来源」插件接口。
 *
 * <p>实现该接口并注册到 {@link ValueGeneratorRegistry} 即可扩展一种值来源。
 * 值来源分两大类：系统生成（新增时自动填、不进表单）与用户填写（进表单让用户提供）。</p>
 */
public interface ValueGenerator {

    /** 唯一标识（存入列配置的 value_generate 字段） */
    String key();

    /** 界面显示名称 */
    String label();

    /** 分类：system=系统自动生成（不进表单）；user=用户填写（进表单） */
    default String category() {
        return "user";
    }

    /** 是否数据库自增：true 表示新增时排除该列，由数据库生成 */
    default boolean databaseGenerated() {
        return false;
    }

    /** 生成值；系统生成类实现此方法，用户填写类返回 null */
    Object generate();
}
