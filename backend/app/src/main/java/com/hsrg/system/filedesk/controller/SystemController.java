package com.hsrg.system.filedesk.controller;

import com.hsrg.spring.aop.log.HttpLoggingIgnore;
import com.hsrg.spring.aop.web.AopWebPointCut;
import com.hsrg.system.common.result.R;
import com.hsrg.system.filedesk.service.SystemService;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.Map;

/**
 * 网盘系统信息：运行环境、健康检查与公告管理。
 */
@Tag(name = "文件管理-系统", description = "网盘运行环境、健康检查与公告管理")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/system")
public class SystemController {

    private final SystemService systemService;

    public SystemController(SystemService systemService) {
        this.systemService = systemService;
    }

    @Operation(summary = "运行环境信息")
    @GetMapping("/os")
    public R<String> os() {
        return R.ok(systemService.osInfo());
    }

    @Operation(summary = "健康检查")
    @HttpLoggingIgnore
    @GetMapping("/ping")
    public R<String> ping() {
        return R.ok(systemService.ping());
    }

    @Operation(summary = "公告摘要", description = "返回公告内容的 MD5，用于客户端判断是否需要刷新")
    @GetMapping("/notice/md5")
    public R<Map<String, String>> noticeMd5() {
        return R.ok(systemService.noticeMd5());
    }

    @Operation(summary = "查看公告")
    @GetMapping("/notice")
    public R<String> notice() {
        return R.ok(systemService.noticeContext());
    }

    @Operation(summary = "修改公告")
    @PutMapping("/notice")
    public R<Void> updateNotice(@RequestBody Map<String, String> body) {
        systemService.updateNotice(body.getOrDefault("content", ""));
        return R.ok();
    }
}
