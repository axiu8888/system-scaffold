package com.hsrg.system.modules.log.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 审计日志。
 * 操作日志与登录日志合并为一张表，靠 {@code logType} 区分：
 * oper 记业务写操作（谁改了哪条数据），login 记认证行为（谁从哪登录、成功与否）。
 * 两类记录共用时间、IP、状态等基础字段，其余字段按类型留空。
 * 异步落库，不做逻辑删除，超期物理删除。
 */
@Data
@TableName("sys_audit_log")
@Schema(description = "审计日志")
public class SysAuditLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "日志 ID")
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    @Schema(description = "日志类型：oper 操作，login 登录")
    private String logType;

    @Schema(description = "日志标题。操作取 @Log.title 或接口摘要，登录取登录成功/失败/退出登录")
    private String title;

    @Schema(description = "业务类型：INSERT/UPDATE/DELETE/GRANT/EXPORT/IMPORT/CLEAN/OTHER/LOGIN/LOGOUT")
    private String businessType;

    @Schema(description = "执行方法，格式 类名.方法名，登录日志为空")
    private String method;

    @Schema(description = "HTTP 请求方法，登录日志为空")
    private String requestMethod;

    @Schema(description = "请求地址，登录日志为空")
    private String requestUrl;

    @Schema(description = "请求参数，已脱敏并截断")
    private String requestParam;

    @Schema(description = "响应结果，仅在失败或开启记录时保存")
    private String responseBody;

    @Schema(description = "状态：0 成功，1 失败")
    private Integer status;

    @Schema(description = "异常信息，含异常栈前若干行")
    private String errorMsg;

    @Schema(description = "耗时，单位毫秒，登录日志为空")
    private Long costTime;

    @Schema(description = "用户 ID，登录失败时为空")
    private String userId;

    @Schema(description = "登录账号，两类记录都有，用于串起同一账号的全部行为")
    private String username;

    @Schema(description = "用户姓名，取实名，没有实名时与账号一致")
    private String realName;

    @Schema(description = "所属机构 ID，用于数据隔离；登录日志取登录成功后的机构")
    private String orgId;

    @Schema(description = "客户端 IP")
    private String ip;

    @Schema(description = "IP 归属地，内网地址标记为内网/本机")
    private String location;

    @Schema(description = "浏览器")
    private String browser;

    @Schema(description = "操作系统")
    private String os;

    @Schema(description = "浏览器 User-Agent")
    private String userAgent;

    @Schema(description = "提示信息或失败原因")
    private String msg;

    @Schema(description = "链路标识，可据此检索服务端文件日志")
    private String traceId;

    @Schema(description = "记录时间")
    @TableField(fill = FieldFill.INSERT)
    private OffsetDateTime createTime;
}
