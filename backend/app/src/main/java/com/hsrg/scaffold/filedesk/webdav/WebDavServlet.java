package com.hsrg.scaffold.filedesk.webdav;

import com.hsrg.scaffold.common.exception.BizException;
import com.hsrg.scaffold.filedesk.entity.FileNode;
import com.hsrg.scaffold.filedesk.entity.Folder;
import com.hsrg.scaffold.filedesk.repository.FileNodeRepository;
import com.hsrg.scaffold.filedesk.repository.FolderRepository;
import com.hsrg.scaffold.filedesk.security.AccountAuth;
import com.hsrg.scaffold.filedesk.service.FolderService;
import com.hsrg.scaffold.filedesk.util.IdUtil;
import com.hsrg.scaffold.filedesk.util.SecurityUtils;
import com.hsrg.scaffold.filedesk.util.StorageService;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.util.List;
import java.util.Optional;

/**
 * Minimal WebDAV (PROPFIND/GET/PUT/DELETE/MKCOL) mapped under /webdav/*
 */
@Component
public class WebDavServlet extends HttpServlet {

    private final FolderRepository folderRepository;
    private final FileNodeRepository fileNodeRepository;
    private final StorageService storageService;
    private final FolderService folderService;
    private final WebDavAuth webDavAuth;

    public WebDavServlet(FolderRepository folderRepository, FileNodeRepository fileNodeRepository,
                         StorageService storageService, FolderService folderService, WebDavAuth webDavAuth) {
        this.folderRepository = folderRepository;
        this.fileNodeRepository = fileNodeRepository;
        this.storageService = storageService;
        this.folderService = folderService;
        this.webDavAuth = webDavAuth;
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!webDavAuth.ensure(req, resp)) {
            return;
        }
        try {
            String method = req.getMethod();
            switch (method) {
                case "OPTIONS" -> {
                    resp.setHeader("DAV", "1,2");
                    resp.setHeader("Allow", "OPTIONS, GET, PUT, DELETE, MKCOL, PROPFIND");
                    resp.setStatus(200);
                }
                case "PROPFIND" -> propfind(req, resp);
                case "GET" -> get(req, resp);
                case "PUT" -> put(req, resp);
                case "DELETE" -> delete(req, resp);
                case "MKCOL" -> mkcol(req, resp);
                default -> resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            }
        } catch (BizException e) {
            if (!resp.isCommitted()) {
                resp.sendError(e.getCode() == 401 ? 401 : 403, e.getMessage());
            }
        }
    }

    private String pathOf(HttpServletRequest req) {
        String uri = req.getRequestURI();
        String context = req.getContextPath();
        if (context != null && !context.isEmpty() && uri.startsWith(context)) {
            uri = uri.substring(context.length());
        }
        String p = uri.replaceFirst("^/webdav/?", "");
        if (p.endsWith("/")) p = p.substring(0, p.length() - 1);
        try {
            p = java.net.URLDecoder.decode(p, java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
        return p;
    }

    private String hrefBase(HttpServletRequest req) {
        String context = req.getContextPath() == null ? "" : req.getContextPath();
        return context + "/webdav/";
    }

    private boolean permit(HttpServletResponse resp, AccountAuth auth) throws IOException {
        try {
            if (auth == null) {
                SecurityUtils.requireBrowse();
            } else {
                SecurityUtils.requireAuth(auth);
            }
            return true;
        } catch (BizException e) {
            int status = e.getCode() == 401 ? 401 : 403;
            resp.sendError(status, e.getMessage());
            return false;
        }
    }

    private ResolveResult resolve(String path) {
        Folder root = folderService.ensureOrgRoot();
        if (path == null || path.isBlank()) {
            return new ResolveResult(root, null, true);
        }
        String[] parts = path.split("/");
        Folder cur = root;
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            if (part.isBlank()) continue;
            boolean last = i == parts.length - 1;
            Optional<Folder> folder = folderRepository.findFirstByFolderParentAndFolderName(cur.getFolderId(), part);
            if (folder.isPresent()) {
                cur = folder.get();
                if (last) return new ResolveResult(cur, null, true);
                continue;
            }
            if (last) {
                Optional<FileNode> file = fileNodeRepository.findByFileParentFolderAndFileName(cur.getFolderId(), part);
                if (file.isPresent()) return new ResolveResult(cur, file.get(), false);
            }
            return null;
        }
        return new ResolveResult(cur, null, true);
    }

    private record ResolveResult(Folder folder, FileNode file, boolean isFolder) {}

    private void propfind(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!permit(resp, null)) return;
        String path = pathOf(req);
        ResolveResult r = resolve(path);
        if (r == null) {
            resp.sendError(404);
            return;
        }
        resp.setStatus(207);
        resp.setContentType("application/xml;charset=UTF-8");
        PrintWriter w = resp.getWriter();
        w.println("<?xml version=\"1.0\" encoding=\"utf-8\"?>");
        w.println("<D:multistatus xmlns:D=\"DAV:\">");
        String hrefBase = hrefBase(req) + (path.isBlank() ? "" : path + (r.isFolder ? "/" : ""));
        writeProp(w, hrefBase, r.isFolder, r.isFolder ? r.folder.getFolderName() : r.file.getFileName(),
                r.isFolder ? 0 : Long.parseLong(r.file.getFileSize()));
        if (r.isFolder) {
            List<Folder> folders = folderRepository.findByFolderParentOrderByFolderNameAsc(r.folder.getFolderId());
            for (Folder f : folders) {
                writeProp(w, hrefBase(req) + join(path, f.getFolderName()) + "/", true, f.getFolderName(), 0);
            }
            List<FileNode> files = fileNodeRepository.findByFileParentFolderOrderByFileNameAsc(r.folder.getFolderId());
            for (FileNode n : files) {
                writeProp(w, hrefBase(req) + join(path, n.getFileName()), false, n.getFileName(), Long.parseLong(n.getFileSize()));
            }
        }
        w.println("</D:multistatus>");
    }

    private String join(String path, String name) {
        return path == null || path.isBlank() ? name : path + "/" + name;
    }

    private void writeProp(PrintWriter w, String href, boolean collection, String name, long size) {
        w.println("<D:response>");
        w.println("<D:href>" + href + "</D:href>");
        w.println("<D:propstat><D:prop>");
        w.println("<D:displayname>" + escape(name) + "</D:displayname>");
        if (collection) {
            w.println("<D:resourcetype><D:collection/></D:resourcetype>");
        } else {
            w.println("<D:resourcetype/>");
            w.println("<D:getcontentlength>" + size + "</D:getcontentlength>");
        }
        w.println("</D:prop><D:status>HTTP/1.1 200 OK</D:status></D:propstat>");
        w.println("</D:response>");
    }

    private String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void get(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        ResolveResult r = resolve(pathOf(req));
        if (r != null && !r.isFolder && !permit(resp, AccountAuth.DOWNLOAD_FILES)) {
            return;
        }
        if (r != null && r.isFolder && !permit(resp, null)) {
            return;
        }
        if (r == null) {
            resp.sendError(404);
            return;
        }
        if (r.isFolder) {
            // directory GET -> treat as PROPFIND listing for browsers
            propfind(req, resp);
            return;
        }
        var path = storageService.resolveBlock(r.file.getFilePath());
        resp.setContentType("application/octet-stream");
        resp.setHeader("Content-Length", String.valueOf(Files.size(path)));
        try (InputStream in = Files.newInputStream(path); OutputStream out = resp.getOutputStream()) {
            in.transferTo(out);
        }
    }

    private void put(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!permit(resp, AccountAuth.UPLOAD_FILES)) return;
        String path = pathOf(req);
        int slash = path.lastIndexOf('/');
        String parentPath = slash < 0 ? "" : path.substring(0, slash);
        String name = slash < 0 ? path : path.substring(slash + 1);
        ResolveResult parent = resolve(parentPath);
        if (parent == null || !parent.isFolder) {
            resp.sendError(409);
            return;
        }
        Optional<FileNode> exist = fileNodeRepository.findByFileParentFolderAndFileName(parent.folder.getFolderId(), name);
        String block = storageService.saveNewBlock(req.getInputStream());
        if (exist.isPresent()) {
            storageService.deleteBlock(exist.get().getFilePath());
            FileNode n = exist.get();
            n.setFilePath(block);
            n.setFileSize(String.valueOf(Files.size(storageService.resolveBlock(block))));
            n.setFileCreationDate(IdUtil.now());
            fileNodeRepository.save(n);
            resp.setStatus(204);
        } else {
            FileNode n = new FileNode();
            n.setFileId(IdUtil.uuid());
            n.setFileName(name);
            n.setFilePath(block);
            n.setFileSize(String.valueOf(Files.size(storageService.resolveBlock(block))));
            n.setFileParentFolder(parent.folder.getFolderId());
            n.setOrgId(parent.folder.getOrgId());
            n.setFileCreationDate(IdUtil.now());
            n.setFileCreator(SecurityUtils.currentUsername());
            fileNodeRepository.save(n);
            resp.setStatus(201);
        }
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!permit(resp, AccountAuth.DELETE_FILE_OR_FOLDER)) return;
        ResolveResult r = resolve(pathOf(req));
        if (r == null) {
            resp.sendError(404);
            return;
        }
        if (r.isFolder) {
            if (r.folder.isOrgRoot()) {
                resp.sendError(403);
                return;
            }
            folderRepository.delete(r.folder);
        } else {
            storageService.deleteBlock(r.file.getFilePath());
            fileNodeRepository.delete(r.file);
        }
        resp.setStatus(204);
    }

    private void mkcol(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!permit(resp, AccountAuth.CREATE_NEW_FOLDER)) return;
        String path = pathOf(req);
        int slash = path.lastIndexOf('/');
        String parentPath = slash < 0 ? "" : path.substring(0, slash);
        String name = slash < 0 ? path : path.substring(slash + 1);
        ResolveResult parent = resolve(parentPath);
        if (parent == null || !parent.isFolder) {
            resp.setStatus(409);
            return;
        }
        if (folderRepository.findFirstByFolderParentAndFolderName(parent.folder.getFolderId(), name).isPresent()) {
            resp.setStatus(405);
            return;
        }
        Folder f = new Folder();
        f.setFolderId(IdUtil.uuid());
        f.setFolderName(name);
        f.setFolderParent(parent.folder.getFolderId());
        f.setOrgId(parent.folder.getOrgId());
        f.setFolderConstraint(parent.folder.getFolderConstraint() == null ? 0 : parent.folder.getFolderConstraint());
        f.setFolderCreationDate(IdUtil.now());
        f.setFolderCreator(SecurityUtils.currentUsername());
        try {
            folderRepository.saveAndFlush(f);
            resp.setStatus(201);
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            resp.setStatus(405);
        }
    }
}
