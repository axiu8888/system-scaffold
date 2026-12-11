package com.hsrg.system.modules.log.constant;

import lombok.Getter;

/**
 * 操作日志业务类型。
 * 前端按 code 渲染标签，库中存字符串，新增类型不影响历史数据。
 */
@Getter
public enum BusinessType {

    OTHER("其它"),
    INSERT("新增"),
    UPDATE("修改"),
    DELETE("删除"),
    GRANT("授权"),
    EXPORT("导出"),
    IMPORT("导入"),
    CLEAN("清空"),
    LOGIN("登录"),
    LOGOUT("登出");

    private final String label;

    BusinessType(String label) {
        this.label = label;
    }
}
