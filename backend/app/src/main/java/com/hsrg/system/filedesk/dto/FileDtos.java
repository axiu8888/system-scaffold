package com.hsrg.system.filedesk.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.Map;

/**
 * 文件管理相关请求/响应 DTO 集合。
 * 每个 record 对应一个接口的数据结构，字段含义见各 record 的 javadoc。
 */
@Schema(description = "文件管理相关请求与响应结构")
public final class FileDtos {
    private FileDtos() {}

    /** 检查上传请求：folderId 目标文件夹，fileNames 待上传的文件名列表。 */
    @Schema(description = "检查上传请求")
    public record CheckUploadRequest(
            @Schema(description = "目标文件夹ID") String folderId,
            @Schema(description = "待上传的文件名列表") List<String> fileNames) {}

    /** 检查上传响应：ok 是否无冲突，overlaps 同名文件，uploadKey 上传凭据。 */
    @Schema(description = "检查上传响应")
    public record CheckUploadResponse(
            @Schema(description = "是否无同名冲突") boolean ok,
            @Schema(description = "冲突的同名文件列表") List<String> overlaps,
            @Schema(description = "上传凭据") String uploadKey) {}

    /** 重命名文件请求。 */
    @Schema(description = "重命名文件请求")
    public record RenameFileRequest(
            @Schema(description = "文件ID") String fileId,
            @Schema(description = "新名称") String newName) {}

    /** 移动/复制请求：targetFolderId 目标文件夹，fileIds/folderIds 待移动项，copy 是否复制，conflictStrategy 冲突处理策略。 */
    @Schema(description = "移动或复制请求")
    public record MoveRequest(
            @Schema(description = "目标文件夹ID") String targetFolderId,
            @Schema(description = "待移动的文件ID列表") List<String> fileIds,
            @Schema(description = "待移动的文件夹ID列表") List<String> folderIds,
            @Schema(description = "是否为复制（false 为移动）") boolean copy,
            @Schema(description = "冲突处理策略") Map<String, String> conflictStrategy) {}

    /** 确认移动响应：列出目标位置已存在的冲突文件/文件夹。 */
    @Schema(description = "确认移动响应")
    public record ConfirmMoveResponse(
            @Schema(description = "冲突的文件名列表") List<String> conflictFiles,
            @Schema(description = "冲突的文件夹名列表") List<String> conflictFolders) {}

    /** 图片信息。 */
    @Schema(description = "图片信息")
    public record PictureInfo(
            @Schema(description = "文件ID") String fileId,
            @Schema(description = "文件名") String fileName,
            @Schema(description = "预览地址") String url,
            @Schema(description = "创建时间") String fileCreationDate,
            @Schema(description = "文件大小") String fileSize) {}

    /** 图片预览列表：pictureViewList 图片列表，index 当前索引。 */
    @Schema(description = "图片预览列表")
    public record PictureViewList(
            @Schema(description = "图片列表") List<PictureInfo> pictureViewList,
            @Schema(description = "当前索引") int index) {}

    /** 音频信息。 */
    @Schema(description = "音频信息")
    public record AudioInfo(
            @Schema(description = "文件ID") String fileId,
            @Schema(description = "文件名") String fileName,
            @Schema(description = "播放地址") String url,
            @Schema(description = "歌手") String artist,
            @Schema(description = "歌词") String lrc,
            @Schema(description = "创建时间") String fileCreationDate,
            @Schema(description = "文件大小") String fileSize) {}

    /** 视频信息：needTranscode 表示是否需要转码。 */
    @Schema(description = "视频信息")
    public record VideoInfo(
            @Schema(description = "文件ID") String fileId,
            @Schema(description = "文件名") String fileName,
            @Schema(description = "是否需要转码") boolean needTranscode) {}

    /** 视频列表项。 */
    @Schema(description = "视频列表项")
    public record VideoItem(
            @Schema(description = "文件ID") String fileId,
            @Schema(description = "文件名") String fileName,
            @Schema(description = "创建时间") String fileCreationDate,
            @Schema(description = "文件大小") String fileSize) {}

    /** 视频预览列表。 */
    @Schema(description = "视频预览列表")
    public record VideoViewList(
            @Schema(description = "视频列表") List<VideoItem> videoViewList,
            @Schema(description = "当前索引") int index) {}

    /** 同目录文件列表项。 */
    @Schema(description = "同目录文件列表项")
    public record SiblingItem(
            @Schema(description = "文件ID") String fileId,
            @Schema(description = "文件名") String fileName,
            @Schema(description = "创建时间") String fileCreationDate,
            @Schema(description = "文件大小") String fileSize) {}

    /** 同目录文件列表。 */
    @Schema(description = "同目录文件列表")
    public record SiblingViewList(
            @Schema(description = "文件列表") List<SiblingItem> items,
            @Schema(description = "当前索引") int index,
            @Schema(description = "文件类别") String category) {}

    /** Excel 工作表：rows 为单元格文本矩阵，truncated 表示是否截断。 */
    @Schema(description = "Excel 工作表")
    public record ExcelSheet(
            @Schema(description = "工作表名") String name,
            @Schema(description = "单元格文本矩阵") List<List<String>> rows,
            @Schema(description = "内容是否被截断") boolean truncated) {}

    /** Excel 预览结果。 */
    @Schema(description = "Excel 预览结果")
    public record ExcelPreview(
            @Schema(description = "文件名") String fileName,
            @Schema(description = "工作表列表") List<ExcelSheet> sheets) {}

    /** PPT 单页：index 页码，title 标题。 */
    @Schema(description = "PPT 单页")
    public record PptSlide(
            @Schema(description = "页码") int index,
            @Schema(description = "页标题") String title) {}

    /** PPT 预览结果。 */
    @Schema(description = "PPT 预览结果")
    public record PptPreview(
            @Schema(description = "文件名") String fileName,
            @Schema(description = "页列表") List<PptSlide> slides) {}

    /** 保存文本内容请求。 */
    @Schema(description = "保存文本内容请求")
    public record SaveTextRequest(
            @Schema(description = "文本内容") String content) {}
}
