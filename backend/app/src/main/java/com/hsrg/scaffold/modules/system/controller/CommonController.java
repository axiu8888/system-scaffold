package com.hsrg.scaffold.modules.system.controller;

import com.hsrg.spring.aop.web.AopWebPointCut;
import com.hsrg.scaffold.common.exception.BizException;
import com.hsrg.scaffold.common.result.R;
import com.hsrg.scaffold.common.utils.IdUtils;
import com.hsrg.scaffold.config.UploadProperties;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Tag(name = "公共接口", description = "文件上传等通用能力")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/sys/common")
@RequiredArgsConstructor
public class CommonController {

    private static final Set<String> ALLOWED_EXT = Set.of("png", "jpg", "jpeg", "gif", "webp", "svg", "ico");

    private final UploadProperties uploadProperties;

    @Operation(summary = "上传图片", description = "上传图片文件（png/jpg/jpeg/gif/webp/svg/ico），最大 2MB，返回可访问 URL")
    @PostMapping("/upload")
    public R<?> upload(
            @Parameter(description = "图片文件") @RequestParam("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BizException("请选择文件");
        }
        if (file.getSize() > uploadProperties.getMaxSize()) {
            throw new BizException("文件过大，最大 2MB");
        }
        String original = file.getOriginalFilename();
        String ext = "";
        if (StringUtils.hasText(original) && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        }
        if (!ALLOWED_EXT.contains(ext)) {
            throw new BizException("仅支持图片：png/jpg/jpeg/gif/webp/svg/ico");
        }

        String day = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String filename = IdUtils.simpleUuid() + "." + ext;
        Path dir = Paths.get(uploadProperties.getDir(), day).toAbsolutePath().normalize();
        Files.createDirectories(dir);
        Path target = dir.resolve(filename);
        file.transferTo(target.toFile());

        String url = uploadProperties.getUrlPrefix() + "/" + day + "/" + filename;
        return R.ok(Map.of(
                "url", url,
                "fileName", filename,
                "originalName", original == null ? filename : original
        ));
    }
}
