package com.hsrg.system.filedesk.controller;

import com.hsrg.spring.aop.log.HttpLoggingIgnore;
import com.hsrg.system.filedesk.common.ApiResponse;
import com.hsrg.system.filedesk.entity.FileNode;
import com.hsrg.system.filedesk.repository.FileNodeRepository;
import com.hsrg.system.filedesk.service.FileService;
import com.hsrg.system.filedesk.service.FolderService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 菜单图标专用接口：复用 filedesk 的存储/入库能力，但隐藏 folderId 等细节，
 * 供 IconPicker 上传与复用。图标统一放「系统图标」文件夹，预览走 /preview/icon/{fileId}。
 */
@RestController
@RequestMapping("/disk/icon")
public class IconController {

    private final FolderService folderService;
    private final FileService fileService;
    private final FileNodeRepository fileNodeRepository;

    public IconController(FolderService folderService, FileService fileService, FileNodeRepository fileNodeRepository) {
        this.folderService = folderService;
        this.fileService = fileService;
        this.fileNodeRepository = fileNodeRepository;
    }

    /** 上传图标：返回字段 fileId，界面值用 filedesk:{fileId} */
    @PostMapping("/upload")
    public ApiResponse<Map<String, String>> upload(@RequestParam("file") MultipartFile file) throws IOException {
        String folderId = folderService.ensureIconFolder().getFolderId();
        FileNode node = fileService.upload(folderId, null, file, true);
        return ApiResponse.ok(Map.of("fileId", node.getFileId()));
    }

    /** 已上传图标列表（系统图标文件夹内所有文件，按文件名） */
    @HttpLoggingIgnore
    @GetMapping("/list")
    public ApiResponse<List<FileNode>> list() {
        String folderId = folderService.ensureIconFolder().getFolderId();
        return ApiResponse.ok(fileNodeRepository.findByFileParentFolderOrderByFileNameAsc(folderId));
    }

    /** 删除图标 */
    @DeleteMapping("/{fileId}")
    public ApiResponse<Void> delete(@PathVariable String fileId) throws IOException {
        fileService.delete(fileId);
        return ApiResponse.ok();
    }
}
