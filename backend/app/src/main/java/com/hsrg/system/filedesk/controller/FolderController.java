package com.hsrg.system.filedesk.controller;

import com.hsrg.spring.aop.web.AopWebPointCut;
import com.hsrg.system.common.result.R;
import com.hsrg.system.filedesk.dto.FolderDtos;
import com.hsrg.system.filedesk.entity.FileNode;
import com.hsrg.system.filedesk.entity.Folder;
import com.hsrg.system.filedesk.service.FileService;
import com.hsrg.system.filedesk.service.FolderService;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文件管理：文件夹的浏览、创建、重命名、删除与搜索。
 */
@Tag(name = "文件管理-文件夹", description = "文件夹的浏览、创建、重命名、删除与搜索")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/folders")
public class FolderController {

    private final FolderService folderService;
    private final FileService fileService;

    public FolderController(FolderService folderService, FileService fileService) {
        this.folderService = folderService;
        this.fileService = fileService;
    }

    @Operation(summary = "查看文件夹", description = "返回指定文件夹的子文件夹、文件列表及权限信息")
    @GetMapping("/view")
    public R<FolderDtos.FolderViewDto> view(@Parameter(description = "文件夹ID，root 表示机构根目录") @RequestParam(defaultValue = "root") String fid) {
        return R.ok(folderService.getFolderView(fid));
    }

    @Operation(summary = "加载更多", description = "分页加载文件夹内剩余的文件夹和文件")
    @GetMapping("/remaining")
    public R<FolderDtos.RemainingViewDto> remaining(
            @Parameter(description = "文件夹ID") @RequestParam String fid,
            @Parameter(description = "文件夹偏移") @RequestParam(defaultValue = "0") int folderOffset,
            @Parameter(description = "文件偏移") @RequestParam(defaultValue = "0") int fileOffset) {
        return R.ok(folderService.getRemaining(fid, folderOffset, fileOffset));
    }

    @Operation(summary = "创建文件夹", description = "支持同名返回已有文件夹（getOrCreate）")
    @PostMapping
    public R<Folder> create(@RequestBody FolderDtos.NewFolderRequest req) {
        boolean getOrCreate = Boolean.TRUE.equals(req.getOrCreate());
        return R.ok(folderService.createFolder(req.parentId(), req.folderName(), req.constraint(), getOrCreate));
    }

    @Operation(summary = "重命名文件夹", description = "可同时修改访问约束")
    @PutMapping("/{folderId}")
    public R<Folder> rename(@Parameter(description = "文件夹ID") @PathVariable String folderId, @RequestBody FolderDtos.RenameFolderRequest req) {
        return R.ok(folderService.renameFolder(folderId, req.newName(), req.constraint()));
    }

    @Operation(summary = "删除文件夹")
    @DeleteMapping("/{folderId}")
    public R<Void> delete(@Parameter(description = "文件夹ID") @PathVariable String folderId) {
        folderService.deleteFolder(folderId);
        return R.ok();
    }

    @Operation(summary = "统计文件夹内容", description = "返回子文件夹数与文件数")
    @GetMapping("/{folderId}/count")
    public R<FolderDtos.FolderCountDto> count(@Parameter(description = "文件夹ID") @PathVariable String folderId) {
        return R.ok(folderService.countContent(folderId));
    }

    @Operation(summary = "搜索", description = "按关键字搜索文件夹与文件")
    @GetMapping("/search")
    public R<Map<String, Object>> search(@Parameter(description = "搜索关键字") @RequestParam String keyword) {
        List<Folder> folders = folderService.searchFolders(keyword);
        List<FileNode> files = fileService.search(keyword);
        Map<String, Object> map = new HashMap<>();
        map.put("folders", folders);
        map.put("files", files);
        return R.ok(map);
    }
}
