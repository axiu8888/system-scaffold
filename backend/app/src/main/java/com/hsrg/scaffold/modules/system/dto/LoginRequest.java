package com.hsrg.scaffold.modules.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "登录请求参数")
public class LoginRequest {

    @Schema(description = "登录用户名", example = "admin")
    private String username;

    @Schema(description = "登录密码")
    private String password;

    @Schema(description = "验证码（开启验证码时必填）")
    private String captcha;

    @Schema(description = "验证码缓存 Key，与获取验证码接口的 path 参数一致")
    private String checkKey;

    @Schema(description = "目标应用标识，用于加载对应菜单/权限")
    private String targetApp;

    @Schema(description = "登录后切换到的机构 ID；为空则使用用户默认机构")
    private String targetOrg;
}
