package com.hsrg.system.filedesk.webdav;

import com.hsrg.spring.aop.log.HttpLoggingIgnore;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.io.IOException;

/**
 * WebDAV 入口控制器：将 /webdav/** 请求转交给 WebDavServlet 处理，供 WebDAV 客户端访问网盘。
 */
@Tag(name = "文件管理-WebDAV", description = "WebDAV 协议入口（供 WebDAV 客户端使用）")
@HttpLoggingIgnore
@RestController
public class WebDavController {

    private final WebDavServlet webDavServlet;

    public WebDavController(WebDavServlet webDavServlet) {
        this.webDavServlet = webDavServlet;
    }

    @Operation(summary = "WebDAV 请求入口", description = "转发所有 WebDAV 方法到 WebDavServlet")
    @RequestMapping({"/webdav", "/webdav/**"})
    public void handle(HttpServletRequest request, HttpServletResponse response) throws IOException {
        webDavServlet.service(request, response);
    }
}
