package com.hsrg.system.filedesk.controller;

import com.hsrg.spring.aop.web.AopWebPointCut;
import com.hsrg.system.common.result.R;
import com.hsrg.system.filedesk.service.LinkService;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.io.IOException;
import java.util.Map;

/**
 * 文件外链：创建链式分享/下载密钥，以及凭密钥公开访问文件。
 * 注意：byChain/byKey 为公开接口（SecurityConfig 已放行），无需登录。
 */
@Tag(name = "文件管理-外链", description = "文件分享外链的创建与公开访问")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/links")
public class LinkController {

    private final LinkService linkService;

    public LinkController(LinkService linkService) {
        this.linkService = linkService;
    }

    @Operation(summary = "创建链式外链", description = "为文件生成链式分享密钥")
    @PostMapping("/chain")
    public R<Map<String, String>> createChain(@RequestBody Map<String, String> body) {
        String key = linkService.createChain(body.get("fileId"));
        return R.ok(Map.of("chainKey", key));
    }

    @Operation(summary = "创建下载密钥")
    @PostMapping("/download-key")
    public R<Map<String, String>> createDownloadKey(@RequestBody Map<String, String> body) {
        String key = linkService.createDownloadKey(body.get("fileId"));
        return R.ok(Map.of("downloadKey", key));
    }

    @Operation(summary = "凭链式密钥访问（公开）", description = "无需登录，凭 chainKey 访问文件")
    @GetMapping("/chain/{chainKey}")
    public ResponseEntity<Resource> byChain(@Parameter(description = "链式密钥") @PathVariable String chainKey) throws IOException {
        return linkService.downloadByChain(chainKey);
    }

    @Operation(summary = "凭下载密钥访问（公开）", description = "无需登录，凭 downloadKey 下载文件")
    @GetMapping("/download/{downloadKey}")
    public ResponseEntity<Resource> byKey(@Parameter(description = "下载密钥") @PathVariable String downloadKey) throws IOException {
        return linkService.downloadByKey(downloadKey);
    }
}
