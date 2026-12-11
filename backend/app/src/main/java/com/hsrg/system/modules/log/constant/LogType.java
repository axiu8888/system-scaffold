package com.hsrg.system.modules.log.constant;

import lombok.Getter;

/**
 * 审计日志类型。库中存 code，前端按 code 切换列表与列。
 */
@Getter
public enum LogType {

    /** 业务写操作：谁改了哪条数据 */
    OPER("oper", "操作"),

    /** 认证行为：谁从哪登录、成功与否 */
    LOGIN("login", "登录");

    private final String code;

    private final String label;

    LogType(String code, String label) {
        this.code = code;
        this.label = label;
    }
}
