package com.hsrg.system.filedesk.service;

import com.hsrg.system.common.exception.BizException;
import com.hsrg.system.filedesk.config.FiledeskProperties;
import com.hsrg.system.filedesk.dto.FolderDtos;
import com.hsrg.system.filedesk.entity.FileNode;
import com.hsrg.system.filedesk.entity.Folder;
import com.hsrg.system.filedesk.repository.FileNodeRepository;
import com.hsrg.system.filedesk.repository.FolderRepository;
import com.hsrg.system.filedesk.security.AccountAuth;
import com.hsrg.system.filedesk.security.UserPrincipal;
import com.hsrg.system.filedesk.util.IdUtil;
import com.hsrg.system.filedesk.util.SecurityUtils;
import com.hsrg.system.filedesk.util.StorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 文件夹业务服务：视图查询、创建、重命名、删除、搜索与机构根目录管理。
 */
@Service
@Slf4j
public class FolderService {

    private final FolderRepository folderRepository;
    private final FileNodeRepository fileNodeRepository;
    private final StorageService storageService;
    private final FiledeskProperties props;

    public FolderService(FolderRepository folderRepository, FileNodeRepository fileNodeRepository,
                         StorageService storageService, FiledeskProperties props) {
        this.folderRepository = folderRepository;
        this.fileNodeRepository = fileNodeRepository;
        this.storageService = storageService;
        this.props = props;
    }

    public Folder requireFolder(String folderId) {
        SecurityUtils.requireBrowse();
        if (folderId == null || folderId.isBlank() || "root".equals(folderId)) {
            return ensureOrgRoot();
        }
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new BizException("文件夹不存在"));
        if (!SecurityUtils.currentOrgId().equals(folder.getOrgId())) {
            throw new BizException("文件夹不存在");
        }
        return folder;
    }

    /** 每个机构一份根目录。请求里的 fid=root 会落到这里，而不是全局固定 id。 */
    public Folder ensureOrgRoot() {
        SecurityUtils.requireBrowse();
        String orgId = SecurityUtils.currentOrgId();
        return folderRepository.findFirstByOrgIdAndFolderParentIsNull(orgId).orElseGet(() -> {
            Folder root = new Folder();
            root.setFolderId(IdUtil.uuid());
            root.setFolderName("根目录");
            root.setFolderParent(null);
            root.setFolderConstraint(0);
            root.setFolderCreationDate(IdUtil.now());
            root.setFolderCreator(SecurityUtils.currentUsername());
            root.setOrgId(orgId);
            try {
                return folderRepository.saveAndFlush(root);
            } catch (DataIntegrityViolationException e) {
                return folderRepository.findFirstByOrgIdAndFolderParentIsNull(orgId).orElseThrow(() -> e);
            }
        });
    }

    /** 系统图标文件夹：固定放在当前用户机构根下，公开可预览。供菜单图标上传/复用。 */
    public Folder ensureIconFolder() {
        SecurityUtils.requireBrowse();
        String orgId = SecurityUtils.currentOrgId();
        Folder root = ensureOrgRoot();
        return folderRepository.findByOrgIdAndFolderName(SecurityUtils.currentOrgId(), "系统图标")
                .orElseGet(() -> {
                    Folder f = new Folder();
                    f.setFolderId(IdUtil.uuid());
                    f.setFolderName("系统图标");
                    f.setFolderParent(root.getFolderId());
                    f.setFolderConstraint(0);
                    f.setFolderCreationDate(IdUtil.now());
                    f.setFolderCreator(SecurityUtils.currentUsername());
                    f.setOrgId(SecurityUtils.currentOrgId());
                    try { return folderRepository.saveAndFlush(f); }
                    catch (DataIntegrityViolationException e) {
                        return folderRepository.findByOrgIdAndFolderName(SecurityUtils.currentOrgId(), "系统图标").orElseThrow(() -> e);
                    }
                });
    }

    public void checkAccess(Folder folder) {
        int c = folder.getFolderConstraint() == null ? 0 : folder.getFolderConstraint();
        // 约定：0 公开，≥1 需登录（文档未定义更严等级；旧的 c≥2 分支不可达）
        if (c >= 1 && SecurityUtils.currentUserOrNull() == null) {
            throw new BizException(401, "mustLogin");
        }
    }

    public FolderDtos.FolderViewDto getFolderView(String fid) {
        Folder folder = requireFolder(fid);
        checkAccess(folder);
        String folderId = folder.getFolderId();

        int step = props.selectStep();
        long folderTotal = folderRepository.countByFolderParent(folderId);
        long fileTotal = fileNodeRepository.countByFileParentFolder(folderId);

        List<Folder> folders = folderRepository.findByFolderParentOrderByFolderNameAsc(
                folderId, PageRequest.of(0, step));
        List<FileNode> files = fileNodeRepository.findByFileParentFolderOrderByFileNameAsc(
                folderId, PageRequest.of(0, step));

        UserPrincipal user = SecurityUtils.currentUserOrNull();
        return new FolderDtos.FolderViewDto(
                folder,
                buildParentList(folder),
                folders,
                files,
                user == null ? null : user.getUsername(),
                user == null ? "" : String.join(",", user.getAuthorities().stream().map(Object::toString).toList()),
                IdUtil.now(),
                true,
                (int) folderTotal,
                (int) fileTotal,
                step
        );
    }

    public FolderDtos.RemainingViewDto getRemaining(String fid, int folderOffset, int fileOffset) {
        Folder folder = requireFolder(fid);
        checkAccess(folder);
        fid = folder.getFolderId();
        int step = props.selectStep();
        List<Folder> folders = folderOffset >= folderRepository.countByFolderParent(fid)
                ? List.of()
                : folderRepository.findByFolderParentOrderByFolderNameAsc(fid, PageRequest.of(folderOffset / step, step));
        // simpler: load all remaining by skipping
        List<Folder> allFolders = folderRepository.findByFolderParentOrderByFolderNameAsc(fid);
        List<FileNode> allFiles = fileNodeRepository.findByFileParentFolderOrderByFileNameAsc(fid);
        List<Folder> remFolders = folderOffset < allFolders.size()
                ? allFolders.subList(Math.min(folderOffset, allFolders.size()), allFolders.size())
                : List.of();
        List<FileNode> remFiles = fileOffset < allFiles.size()
                ? allFiles.subList(Math.min(fileOffset, allFiles.size()), allFiles.size())
                : List.of();
        return new FolderDtos.RemainingViewDto(remFolders, remFiles);
    }

    private List<Folder> buildParentList(Folder folder) {
        List<Folder> list = new ArrayList<>();
        Folder cur = folder;
        while (cur != null) {
            list.add(cur);
            if (cur.getFolderParent() == null || cur.getFolderParent().isBlank()) {
                break;
            }
            cur = folderRepository.findById(cur.getFolderParent()).orElse(null);
        }
        Collections.reverse(list);
        return list;
    }

    /**
     * @param getOrCreate true：同名则返回已有（目录上传幂等）；false：同名则报错（手动新建）
     */
    public Folder createFolder(String parentId, String name, Integer constraint, boolean getOrCreate) {
        SecurityUtils.requireAuth(AccountAuth.CREATE_NEW_FOLDER);
        Folder parent = requireFolder(parentId);
        checkAccess(parent);
        parentId = parent.getFolderId();
        var existing = folderRepository.findFirstByFolderParentAndFolderName(parentId, name);
        if (existing.isPresent()) {
            if (getOrCreate) {
                return existing.get();
            }
            throw new BizException("文件夹名称已存在");
        }
        int c = constraint == null ? parent.getFolderConstraint() : constraint;
        if (c < parent.getFolderConstraint()) {
            c = parent.getFolderConstraint();
        }
        Folder folder = new Folder();
        folder.setFolderId(IdUtil.uuid());
        folder.setFolderName(name);
        folder.setFolderParent(parent.getFolderId());
        folder.setOrgId(parent.getOrgId());
        folder.setFolderConstraint(c);
        folder.setFolderCreationDate(IdUtil.now());
        folder.setFolderCreator(SecurityUtils.currentUsername());
        try {
            return folderRepository.saveAndFlush(folder);
        } catch (DataIntegrityViolationException e) {
            if (!getOrCreate) {
                throw new BizException("文件夹名称已存在");
            }
            return folderRepository.findFirstByFolderParentAndFolderName(parentId, name)
                    .orElseThrow(() -> e);
        }
    }

    /** 兼容旧调用：默认 get-or-create（目录上传） */
    public Folder createFolder(String parentId, String name, Integer constraint) {
        return createFolder(parentId, name, constraint, true);
    }

    @Transactional
    public Folder renameFolder(String folderId, String newName, Integer constraint) {
        SecurityUtils.requireAuth(AccountAuth.RENAME_FILE_OR_FOLDER);
        Folder folder = requireFolder(folderId);
        if (folder.isOrgRoot()) {
            throw new BizException("根目录不可重命名");
        }
        checkAccess(folder);
        folderRepository.findFirstByFolderParentAndFolderName(folder.getFolderParent(), newName)
                .filter(f -> !f.getFolderId().equals(folderId))
                .ifPresent(f -> { throw new BizException("文件夹名称已存在"); });
        folder.setFolderName(newName);
        if (constraint != null) {
            folder.setFolderConstraint(constraint);
        }
        return folderRepository.save(folder);
    }

    @Transactional
    public void deleteFolder(String folderId) {
        SecurityUtils.requireAuth(AccountAuth.DELETE_FILE_OR_FOLDER);
        Folder folder = requireFolder(folderId);
        if (folder.isOrgRoot()) {
            throw new BizException("根目录不可删除");
        }
        checkAccess(folder);
        deleteFolderRecursive(folderId);
    }

    private void deleteFolderRecursive(String folderId) {
        for (Folder child : folderRepository.findByFolderParentOrderByFolderNameAsc(folderId)) {
            deleteFolderRecursive(child.getFolderId());
        }
        for (FileNode file : fileNodeRepository.findByFileParentFolderOrderByFileNameAsc(folderId)) {
            try {
                storageService.deleteBlock(file.getFilePath());
            } catch (IOException ignored) {
            }
            fileNodeRepository.delete(file);
        }
        folderRepository.deleteById(folderId);
    }

    public FolderDtos.FolderCountDto countContent(String folderId) {
        Folder folder = requireFolder(folderId);
        checkAccess(folder);
        long folders = 0;
        long files = 0;
        long size = 0;
        List<String> queue = new ArrayList<>();
        queue.add(folderId);
        while (!queue.isEmpty()) {
            String id = queue.remove(0);
            folders += folderRepository.countByFolderParent(id);
            for (Folder f : folderRepository.findByFolderParentOrderByFolderNameAsc(id)) {
                queue.add(f.getFolderId());
            }
            List<FileNode> fileList = fileNodeRepository.findByFileParentFolderOrderByFileNameAsc(id);
            files += fileList.size();
            for (FileNode n : fileList) {
                try {
                    size += Long.parseLong(n.getFileSize());
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return new FolderDtos.FolderCountDto(folders, files, formatSize(size));
    }

    private String formatSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.2f KB", size / 1024.0);
        if (size < 1024L * 1024 * 1024) return String.format("%.2f MB", size / (1024.0 * 1024));
        return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
    }

    public List<Folder> searchFolders(String keyword) {
        SecurityUtils.requireBrowse();
        return folderRepository.findByOrgIdAndFolderNameContainingIgnoreCase(SecurityUtils.currentOrgId(), keyword);
    }
}
