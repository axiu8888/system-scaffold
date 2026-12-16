package com.hsrg.system.modules.system.controller;

import com.hsrg.spring.aop.web.AopWebPointCut;
import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hsrg.system.common.exception.BizException;
import com.hsrg.system.common.result.R;
import com.hsrg.system.common.result.ResultCode;
import com.hsrg.system.common.utils.SecurityUtils;
import com.hsrg.system.modules.log.annotation.Log;
import com.hsrg.system.modules.log.support.LoginLogRecorder;
import com.hsrg.system.modules.system.dto.LoginRequest;
import com.hsrg.system.modules.system.entity.SysUser;
import com.hsrg.system.modules.system.entity.SysUserOrg;
import com.hsrg.system.modules.system.mapper.SysUserMapper;
import com.hsrg.system.modules.system.mapper.SysUserOrgMapper;
import com.hsrg.system.modules.system.service.UserService;
import com.hsrg.system.security.JwtTokenProvider;
import com.hsrg.system.security.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Tag(name = "登录认证", description = "登录、登出、验证码、切换机构、刷新令牌等接口")
@AopWebPointCut
@RestController
@RequestMapping("/sys")
@RequiredArgsConstructor
public class LoginController {

    private static final String CAPTCHA_KEY_PREFIX = "system:captcha:";
    private static final boolean CAPTCHA_ENABLED = false;

    private final SysUserMapper userMapper;
    private final SysUserOrgMapper userOrgMapper;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final StringRedisTemplate stringRedisTemplate;
    private final LoginLogRecorder loginLogRecorder;

    @Operation(summary = "用户登录", description = "校验用户名密码（可选验证码），返回 accessToken、refreshToken 与用户信息")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "登录请求体，含用户名、密码及可选验证码/目标机构")
    @PostMapping("/login")
    @Log(exclude = true)
    public R<?> login(@RequestBody LoginRequest request) {
        try {
            LoginOutcome outcome = doLogin(request);
            loginLogRecorder.loginSuccess(outcome.loginUser());
            return outcome.response();
        } catch (RuntimeException e) {
            // 失败必须落库，否则密码爆破无从排查
            loginLogRecorder.loginFail(request.getUsername(), e.getMessage());
            throw e;
        }
    }

    /**
     * 登录结果：响应体 + 登录用户，便于登录日志一并记录用户与机构。
     */
    private record LoginOutcome(R<?> response, LoginUser loginUser) {
    }

    private LoginOutcome doLogin(LoginRequest request) {
        if (CAPTCHA_ENABLED) {
            validateCaptcha(request.getCheckKey(), request.getCaptcha());
        }
        if (!StringUtils.hasText(request.getUsername()) || !StringUtils.hasText(request.getPassword())) {
            throw new BizException("用户名或密码不能为空");
        }
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.getUsername()));
        if (user == null) {
            throw new BizException("用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() != 1) {
            throw new BizException("账号已冻结");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        String orgId = request.getTargetOrg();
        if (!StringUtils.hasText(orgId)) {
            orgId = user.getOrgId();
        }
        if (StringUtils.hasText(orgId) && !SecurityUtils.isSuperAdmin(user.getUsername())) {
            Long bind = userOrgMapper.selectCount(new LambdaQueryWrapper<SysUserOrg>()
                    .eq(SysUserOrg::getUserId, user.getId())
                    .eq(SysUserOrg::getOrgId, orgId));
            if (bind == null || bind == 0) {
                throw new BizException("无权切换到该机构");
            }
        }
        if (StringUtils.hasText(orgId) && !orgId.equals(user.getOrgId())) {
            user.setOrgId(orgId);
            userMapper.updateById(user);
        }
        LoginUser loginUser = userService.buildLoginUser(user, orgId, request.getTargetApp());
        String token = jwtTokenProvider.createAccessToken(loginUser);
        String refreshToken = jwtTokenProvider.createRefreshToken(loginUser);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("refreshToken", refreshToken);
        result.put("userInfo", userService.toUserInfo(user));
        return new LoginOutcome(R.ok(result), loginUser);
    }

    @Operation(summary = "退出登录", description = "客户端清除本地 Token；服务端无状态会话下返回成功即可")
    @SecurityRequirement(name = "Authorization")
    @PostMapping("/logout")
    public R<?> logout() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser != null) {
            loginLogRecorder.logout(loginUser);
        }
        return R.ok("退出成功", null);
    }

    @Operation(summary = "获取当前用户信息", description = "根据 Token 返回当前登录用户详细信息")
    @SecurityRequirement(name = "Authorization")
    @GetMapping("/user/getUserInfo")
    public R<?> getUserInfo() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            throw new BizException("未登录");
        }
        SysUser user = userMapper.selectById(loginUser.getUserId());
        if (user == null) {
            throw new BizException("用户不存在");
        }
        return R.ok(userService.toUserInfo(user));
    }

    @Operation(summary = "切换登录机构", description = "切换当前用户所属机构并重新签发 Token")
    @SecurityRequirement(name = "Authorization")
    @PostMapping("/change/org")
    public R<?> changeOrg(
            @Parameter(description = "目标机构 ID") @RequestParam String orgId) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            throw new BizException("未登录");
        }
        SysUser user = userMapper.selectById(loginUser.getUserId());
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if (!SecurityUtils.isSuperAdmin()) {
            Long bind = userOrgMapper.selectCount(new LambdaQueryWrapper<SysUserOrg>()
                    .eq(SysUserOrg::getUserId, user.getId())
                    .eq(SysUserOrg::getOrgId, orgId));
            if (bind == null || bind == 0) {
                throw new BizException("无权切换到该机构");
            }
        }
        user.setOrgId(orgId);
        userMapper.updateById(user);
        LoginUser newLogin = userService.buildLoginUser(user, orgId, loginUser.getTargetApp());
        Map<String, Object> result = new HashMap<>();
        result.put("token", jwtTokenProvider.createAccessToken(newLogin));
        result.put("refreshToken", jwtTokenProvider.createRefreshToken(newLogin));
        result.put("userInfo", userService.toUserInfo(user));
        return R.ok(result);
    }

    @Operation(summary = "获取图形验证码", description = "按 key 生成验证码图片 Base64，并缓存 60 秒")
    @GetMapping("/randomImage/{key}")
    public R<?> randomImage(
            @Parameter(description = "验证码缓存 Key，登录时原样回传为 checkKey") @PathVariable String key) {
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(120, 40, 4, 20);
        stringRedisTemplate.opsForValue().set(CAPTCHA_KEY_PREFIX + key, captcha.getCode(), 60, TimeUnit.SECONDS);
        Map<String, Object> result = new HashMap<>();
        result.put("base64", captcha.getImageBase64Data());
        return R.ok(result);
    }

    @Operation(summary = "登录页配置", description = "返回是否启用验证码等登录相关配置")
    @GetMapping("/login/config")
    public R<?> loginConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("captchaEnabled", CAPTCHA_ENABLED);
        return R.ok(config);
    }

    @Operation(summary = "刷新访问令牌", description = "使用 refreshToken 换取新的 accessToken 与 refreshToken")
    @GetMapping("/token/refresh")
    public R<?> refresh(
            @Parameter(description = "刷新令牌 refreshToken") @RequestParam("refresh") String refresh) {
        if (!jwtTokenProvider.validate(refresh) || !jwtTokenProvider.isRefreshToken(refresh)) {
            // 401 而不是普通业务失败：前端据此判定会话彻底失效，直接退出登录
            throw new BizException(ResultCode.UNAUTHORIZED, "刷新令牌已失效，请重新登录");
        }
        String userId = jwtTokenProvider.getUserId(refresh);
        SysUser user = userMapper.selectById(userId);
        if (user == null || (user.getStatus() != null && user.getStatus() != 1)) {
            throw new BizException(ResultCode.UNAUTHORIZED, "用户不可用，请重新登录");
        }
        var claims = jwtTokenProvider.parse(refresh);
        LoginUser loginUser = userService.buildLoginUser(user,
                claims.get("orgId", String.class),
                claims.get("targetApp", String.class));
        Map<String, Object> result = new HashMap<>();
        result.put("token", jwtTokenProvider.createAccessToken(loginUser));
        result.put("refreshToken", jwtTokenProvider.createRefreshToken(loginUser));
        return R.ok(result);
    }

    private void validateCaptcha(String checkKey, String captcha) {
        if (!StringUtils.hasText(checkKey) || !StringUtils.hasText(captcha)) {
            throw new BizException("验证码不能为空");
        }
        String cache = stringRedisTemplate.opsForValue().get(CAPTCHA_KEY_PREFIX + checkKey);
        stringRedisTemplate.delete(CAPTCHA_KEY_PREFIX + checkKey);
        if (cache == null || !cache.equalsIgnoreCase(captcha)) {
            throw new BizException("验证码错误");
        }
    }
}
