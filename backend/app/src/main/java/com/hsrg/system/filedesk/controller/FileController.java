package com.hsrg.system.filedesk.controller;

import com.hsrg.spring.aop.log.HttpLoggingIgnore;
import com.hsrg.spring.aop.web.AopWebPointCut;
import com.hsrg.system.common.result.R;
import com.hsrg.system.filedesk.dto.FileDtos;
import com.hsrg.system.filedesk.entity.FileNode;
import com.hsrg.system.filedesk.service.FileService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 文件管理：文件的上传、重命名、删除、移动、下载与打包下载。
 */
@Tag(name = "文件管理-文件", description = "文件的上传、重命名、删除、移动与下载")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/disk/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @Operation(summary = "检查上传", description = "检查目标文件夹下是否有同名文件，返回上传凭据")
    @PostMapping("/check-upload")
    public R<FileDtos.CheckUploadResponse> checkUpload(@RequestBody FileDtos.CheckUploadRequest req) {
        return R.ok(fileService.checkUpload(req.folderId(), req.fileNames()));
    }

    @Operation(summary = "上传文件", description = "上传文件到指定文件夹")
    @PostMapping("/upload")
    public R<FileNode> upload(
            @Parameter(description = "目标文件夹ID") @RequestParam String folderId,
            @Parameter(description = "上传凭据") @RequestParam(required = false) String uploadKey,
            @Parameter(description = "是否覆盖同名文件") @RequestParam(defaultValue = "false") boolean overwrite,
            @Parameter(description = "文件") @RequestParam("file") MultipartFile file) throws IOException {
        return R.ok(fileService.upload(folderId, uploadKey, file, overwrite));
    }

    @Operation(summary = "重命名文件")
    @PutMapping("/{fileId}")
    public R<Void> rename(
            @Parameter(description = "文件ID") @PathVariable String fileId,
            @RequestBody FileDtos.RenameFileRequest req) {
        fileService.rename(fileId, req.newName());
        return R.ok();
    }

    @Operation(summary = "保存文本文件内容")
    @HttpLoggingIgnore
    @PutMapping("/{fileId}/content")
    public R<FileNode> saveText(
            @Parameter(description = "文件ID") @PathVariable String fileId,
            @RequestBody FileDtos.SaveTextRequest req) throws IOException {
        return R.ok(fileService.saveTextContent(fileId, req == null ? "" : req.content()));
    }

    @Operation(summary = "删除文件")
    @DeleteMapping("/{fileId}")
    public R<Void> delete(@Parameter(description = "文件ID") @PathVariable String fileId) throws IOException {
        fileService.delete(fileId);
        return R.ok();
    }

    @Operation(summary = "批量删除", description = "body 含 fileIds 与 folderIds 两个列表")
    @PostMapping("/batch-delete")
    public R<Void> batchDelete(@RequestBody Map<String, List<String>> body) throws IOException {
        fileService.deleteBatch(body.get("fileIds"), body.get("folderIds"));
        return R.ok();
    }

    @Operation(summary = "下载文件")
    @GetMapping("/{fileId}/download")
    public ResponseEntity<Resource> download(@Parameter(description = "文件ID") @PathVariable String fileId) throws IOException {
        return fileService.download(fileId);
    }

    @Operation(summary = "确认移动", description = "检查目标位置冲突，返回移动计划")
    @PostMapping("/confirm-move")
    public R<FileDtos.ConfirmMoveResponse> confirmMove(@RequestBody FileDtos.MoveRequest req) {
        return R.ok(fileService.confirmMove(req.targetFolderId(), req.fileIds(), req.folderIds()));
    }

    @Operation(summary = "移动或复制文件")
    @PostMapping("/move")
    public R<Void> move(@RequestBody FileDtos.MoveRequest req) throws IOException {
        fileService.moveOrCopy(req);
        return R.ok();
    }

    @Operation(summary = "打包下载", description = "将多个文件打包为 zip 下载")
    @PostMapping("/zip")
    public ResponseEntity<StreamingResponseBody> zip(@RequestBody Map<String, List<String>> body) {
        List<String> ids = body.get("fileIds");
        StreamingResponseBody stream = fileService.zipDownload(ids);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=download.zip")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(stream);
    }
}
