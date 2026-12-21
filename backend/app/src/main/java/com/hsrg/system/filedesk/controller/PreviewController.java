package com.hsrg.system.filedesk.controller;

import com.hsrg.spring.aop.log.HttpLoggingIgnore;
import com.hsrg.spring.aop.web.AopWebPointCut;
import com.hsrg.system.common.result.R;
import com.hsrg.system.filedesk.dto.FileDtos;
import com.hsrg.system.filedesk.entity.FileNode;
import com.hsrg.system.filedesk.service.FileService;
import com.hsrg.system.filedesk.service.PreviewService;
import com.hsrg.system.filedesk.util.ContentDispositionUtil;
import com.hsrg.system.filedesk.util.StorageService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * 文件预览：图片、音频、视频、Office、PDF、文本等多种格式的预览与转码状态查询。
 * 注意：resource/icon 等为公开接口（SecurityConfig 已放行），供 <img> 等匿名渲染。
 */
@Tag(name = "文件管理-预览", description = "各类文件的预览、缩略图与转码状态查询")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/preview")
public class PreviewController {

    private final PreviewService previewService;
    private final FileService fileService;
    private final StorageService storageService;

    public PreviewController(PreviewService previewService, FileService fileService, StorageService storageService) {
        this.previewService = previewService;
        this.fileService = fileService;
        this.storageService = storageService;
    }

    @Operation(summary = "图片预览列表")
    @GetMapping("/pictures")
    public R<FileDtos.PictureViewList> pictures(@RequestParam String fileId) {
        return R.ok(previewService.pictures(fileId));
    }

    @Operation(summary = "音频预览列表")
    @GetMapping("/audios")
    public R<List<FileDtos.AudioInfo>> audios(@RequestParam String folderId) {
        return R.ok(previewService.audios(folderId));
    }

    @Operation(summary = "视频信息")
    @GetMapping("/video")
    public R<FileDtos.VideoInfo> video(@RequestParam String fileId) {
        return R.ok(previewService.video(fileId));
    }

    @Operation(summary = "视频预览列表")
    @GetMapping("/videos")
    public R<FileDtos.VideoViewList> videos(@RequestParam String fileId) {
        return R.ok(previewService.videos(fileId));
    }

    @Operation(summary = "同目录文件列表")
    @GetMapping("/siblings")
    public R<FileDtos.SiblingViewList> siblings(@RequestParam String fileId) {
        return R.ok(previewService.siblings(fileId));
    }

    @Operation(summary = "Excel 预览")
    @GetMapping("/excel")
    public R<FileDtos.ExcelPreview> excel(@RequestParam String fileId) {
        return R.ok(previewService.excelPreview(fileId));
    }

    @Operation(summary = "PPT 预览")
    @GetMapping("/ppt")
    public R<FileDtos.PptPreview> ppt(@RequestParam String fileId) {
        return R.ok(previewService.pptPreview(fileId));
    }

    @HttpLoggingIgnore
    @Operation(summary = "缩略图（公开）")
    @GetMapping("/thumb/{fileId}")
    public ResponseEntity<byte[]> thumb(@PathVariable String fileId) {
        byte[] jpeg = previewService.thumbnailJpeg(fileId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "private, max-age=300, must-revalidate")
                .contentType(MediaType.IMAGE_JPEG)
                .body(jpeg);
    }

    @HttpLoggingIgnore
    @Operation(summary = "PPT 单页图片（公开）")
    @GetMapping("/ppt-slide/{fileId}/{index}")
    public ResponseEntity<byte[]> pptSlide(@PathVariable String fileId, @PathVariable int index) {
        byte[] png = previewService.pptSlidePng(fileId, index);
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "private, max-age=120")
                .contentType(MediaType.IMAGE_PNG)
                .body(png);
    }

    @Operation(summary = "转码状态查询")
    @GetMapping("/transcode-status")
    public R<String> transcode(@RequestParam String fileId) {
        return R.ok(previewService.transcodeStatus(fileId));
    }

    @HttpLoggingIgnore
    @Operation(summary = "文件原始内容（公开）")
    @GetMapping("/resource/{fileId}")
    public ResponseEntity<StreamingResponseBody> resource(@PathVariable String fileId,
                                                          HttpServletRequest request) throws IOException {
        FileNode node = fileService.requireAccessibleFile(fileId);
        Path path = storageService.resolveBlock(node.getFilePath());
        long fileLength = Files.size(path);
        String contentType = probeContentType(node.getFileName());
        String range = request.getHeader(HttpHeaders.RANGE);

        if (range != null && range.startsWith("bytes=")) {
            String[] parts = range.substring(6).split("-", 2);
            long start;
            long end;
            try {
                start = parts[0].isEmpty() ? 0 : Long.parseLong(parts[0]);
                end = parts.length > 1 && !parts[1].isEmpty() ? Long.parseLong(parts[1]) : fileLength - 1;
            } catch (NumberFormatException e) {
                return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE)
                        .header(HttpHeaders.CONTENT_RANGE, "bytes */" + fileLength)
                        .build();
            }
            if (fileLength == 0 || start < 0 || start >= fileLength || end < start) {
                return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE)
                        .header(HttpHeaders.CONTENT_RANGE, "bytes */" + fileLength)
                        .build();
            }
            if (end >= fileLength) {
                end = fileLength - 1;
            }
            long contentLength = end - start + 1;
            long finalStart = start;
            long finalEnd = end;
            StreamingResponseBody body = outputStream -> {
                try (RandomAccessFile raf = new RandomAccessFile(path.toFile(), "r")) {
                    raf.seek(finalStart);
                    byte[] buf = new byte[8192];
                    long remaining = finalEnd - finalStart + 1;
                    while (remaining > 0) {
                        int read = raf.read(buf, 0, (int) Math.min(buf.length, remaining));
                        if (read < 0) {
                            break;
                        }
                        outputStream.write(buf, 0, read);
                        remaining -= read;
                    }
                } catch (IOException ex) {
                    // 客户端中断（拖动进度条/关闭页面）时忽略
                    if (!isClientAbort(ex)) {
                        throw ex;
                    }
                }
            };
            return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                    .header(HttpHeaders.CONTENT_TYPE, contentType)
                    .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                    .header(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + fileLength)
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(contentLength))
                    .body(body);
        }

        StreamingResponseBody body = outputStream -> {
            try (InputStream in = Files.newInputStream(path)) {
                in.transferTo(outputStream);
            } catch (IOException ex) {
                if (!isClientAbort(ex)) {
                    throw ex;
                }
            }
        };
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, contentType)
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(fileLength))
                .body(body);
    }

    /**
     * 菜单图标专用预览：fileId 为随机 UUID，仅校验文件存在，供 <img> 匿名/跨域渲染。
     */
    @HttpLoggingIgnore
    @Operation(summary = "菜单图标预览（公开）")
    @GetMapping("/icon/{fileId}")
    public ResponseEntity<StreamingResponseBody> icon(@PathVariable String fileId) throws IOException {
        // 图标供 <img> 匿名渲染：只按 fileId 取文件，不校验登录/机构（fileId 随机 UUID 不可枚举）
        FileNode node = fileService.loadFile(fileId);
        Path path = storageService.resolveBlock(node.getFilePath());
        long fileLength = Files.size(path);
        String contentType = probeContentType(node.getFileName());
        StreamingResponseBody body = outputStream -> {
            try (InputStream in = Files.newInputStream(path)) {
                in.transferTo(outputStream);
            } catch (IOException ex) {
                if (!isClientAbort(ex)) throw ex;
            }
        };
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, contentType)
                .header(HttpHeaders.CACHE_CONTROL, "public, max-age=86400")
                .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(fileLength))
                .body(body);
    }

    @Operation(summary = "文本转 PDF 预览")
    @GetMapping({"/txt-pdf/{fileId}", "/txt-pdf/{fileId}/{fileName}"})
    public ResponseEntity<StreamingResponseBody> txtPdf(
            @PathVariable String fileId,
            @PathVariable(required = false) String fileName) {
        FileNode node = fileService.requireFile(fileId);
        String display = displayName(fileName, stripExt(node.getFileName()) + ".pdf");
        StreamingResponseBody body = out -> previewService.writeTxtAsPdf(fileId, out);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDispositionUtil.inline(display))
                .contentType(MediaType.APPLICATION_PDF)
                .body(body);
    }

    @Operation(summary = "PDF 预览")
    @GetMapping({"/pdf/{fileId}", "/pdf/{fileId}/{fileName}"})
    public ResponseEntity<StreamingResponseBody> pdf(
            @PathVariable String fileId,
            @PathVariable(required = false) String fileName) {
        FileNode node = fileService.requireFile(fileId);
        String display = displayName(fileName, node.getFileName());
        StreamingResponseBody body = out -> previewService.writePdfDirect(fileId, out);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDispositionUtil.inline(display))
                .contentType(MediaType.APPLICATION_PDF)
                .body(body);
    }

    @Operation(summary = "Office 转 PDF 预览")
    @GetMapping({"/office-pdf/{fileId}", "/office-pdf/{fileId}/{fileName}"})
    public ResponseEntity<StreamingResponseBody> officePdf(
            @PathVariable String fileId,
            @PathVariable(required = false) String fileName) {
        FileNode node = fileService.requireFile(fileId);
        String display = displayName(fileName, stripExt(node.getFileName()) + ".pdf");
        StreamingResponseBody body = out -> previewService.writeOfficeAsPdf(fileId, out);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDispositionUtil.inline(display))
                .contentType(MediaType.APPLICATION_PDF)
                .body(body);
    }

    private String probeContentType(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        if (n.endsWith(".mp4")) return "video/mp4";
        if (n.endsWith(".mp3")) return "audio/mpeg";
        if (n.endsWith(".png")) return "image/png";
        if (n.endsWith(".jpg") || n.endsWith(".jpeg")) return "image/jpeg";
        if (n.endsWith(".gif")) return "image/gif";
        if (n.endsWith(".webp")) return "image/webp";
        if (n.endsWith(".pdf")) return "application/pdf";
        if (n.endsWith(".epub")) return "application/epub+zip";
        if (n.endsWith(".mobi") || n.endsWith(".azw") || n.endsWith(".azw3")) return "application/x-mobipocket-ebook";
        if (n.endsWith(".html") || n.endsWith(".htm")) return "text/html;charset=UTF-8";
        if (n.endsWith(".css")) return "text/css;charset=UTF-8";
        if (n.endsWith(".js") || n.endsWith(".mjs") || n.endsWith(".cjs")) return "text/javascript;charset=UTF-8";
        if (n.endsWith(".json")) return "application/json;charset=UTF-8";
        if (n.endsWith(".xml")) return "application/xml;charset=UTF-8";
        if (n.endsWith(".svg")) return "image/svg+xml";
        if (n.endsWith(".md") || n.endsWith(".markdown") || n.endsWith(".txt") || n.endsWith(".log")
                || n.endsWith(".yml") || n.endsWith(".yaml") || n.endsWith(".ini") || n.endsWith(".conf")
                || n.endsWith(".csv") || n.endsWith(".ts") || n.endsWith(".tsx") || n.endsWith(".jsx")
                || n.endsWith(".vue") || n.endsWith(".java") || n.endsWith(".py") || n.endsWith(".go")
                || n.endsWith(".sql") || n.endsWith(".sh") || n.endsWith(".bat") || n.endsWith(".properties")) {
            return "text/plain;charset=UTF-8";
        }
        return MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }

    private static String stripExt(String name) {
        int i = name.lastIndexOf('.');
        return i > 0 ? name.substring(0, i) : name;
    }

    private static String displayName(String fromPath, String fallback) {
        if (fromPath == null || fromPath.isBlank()) {
            return fallback;
        }
        return fromPath;
    }

    private static boolean isClientAbort(Throwable e) {
        while (e != null) {
            String name = e.getClass().getName();
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (name.contains("ClientAbortException")
                    || msg.contains("Broken pipe")
                    || msg.contains("Connection reset")
                    || msg.contains("Abort")) {
                return true;
            }
            e = e.getCause();
        }
        return false;
    }
}
