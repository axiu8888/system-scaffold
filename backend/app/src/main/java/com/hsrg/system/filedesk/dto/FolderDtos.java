package com.hsrg.system.filedesk.dto;

import com.hsrg.system.filedesk.entity.FileNode;
import com.hsrg.system.filedesk.entity.Folder;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * 文件夹管理相关请求/响应 DTO 集合。
 */
@Schema(description = "文件夹管理相关请求与响应结构")
public final class FolderDtos {
    private FolderDtos() {}

    /**
     * 文件夹视图：folder 当前文件夹，parentList 面包屑，folderList/fileList 子项，
     * account/authList 当前用户与权限，allowDownload 是否允许下载，offset/step 用于分页加载。
     */
    @Schema(description = "文件夹视图")
    public record FolderViewDto(
            @Schema(description = "当前文件夹") Folder folder,
            @Schema(description = "父级文件夹列表（面包屑）") List<Folder> parentList,
            @Schema(description = "子文件夹列表") List<Folder> folderList,
            @Schema(description = "文件列表") List<FileNode> fileList,
            @Schema(description = "当前账号") String account,
            @Schema(description = "权限列表") String authList,
            @Schema(description = "发布时间") String publishTime,
            @Schema(description = "是否允许下载") boolean allowDownload,
            @Schema(description = "文件夹分页偏移") int foldersOffset,
            @Schema(description = "文件分页偏移") int filesOffset,
            @Schema(description = "选择步长") int selectStep
    ) {}

    /** 加载更多响应：追加的子文件夹与文件。 */
    @Schema(description = "加载更多响应")
    public record RemainingViewDto(
            @Schema(description = "子文件夹列表") List<Folder> folderList,
            @Schema(description = "文件列表") List<FileNode> fileList) {}

    /** 新建文件夹请求：constraint 访问约束，getOrCreate 同名时返回已有。 */
    @Schema(description = "新建文件夹请求")
    public record NewFolderRequest(
            @Schema(description = "父文件夹ID") String parentId,
            @Schema(description = "文件夹名") String folderName,
            @Schema(description = "访问约束") Integer constraint,
            @Schema(description = "同名时返回已有文件夹") Boolean getOrCreate) {}

    /** 重命名文件夹请求。 */
    @Schema(description = "重命名文件夹请求")
    public record RenameFolderRequest(
            @Schema(description = "文件夹ID") String folderId,
            @Schema(description = "新名称") String newName,
            @Schema(description = "访问约束") Integer constraint) {}

    /** 文件夹内容统计：子文件夹数、文件数、总大小。 */
    @Schema(description = "文件夹内容统计")
    public record FolderCountDto(
            @Schema(description = "子文件夹数") long folderCount,
            @Schema(description = "文件数") long fileCount,
            @Schema(description = "总大小") String totalSize) {}
}
