package com.hsrg.system.filedesk.repository;

import com.hsrg.system.filedesk.entity.FileNode;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * 文件节点的数据访问接口。
 */
public interface FileNodeRepository extends JpaRepository<FileNode, String> {
    List<FileNode> findByFileParentFolderOrderByFileNameAsc(String parentId);
    List<FileNode> findByFileParentFolderOrderByFileNameAsc(String parentId, Pageable pageable);
    long countByFileParentFolder(String parentId);
    Optional<FileNode> findByFileParentFolderAndFileName(String parentId, String fileName);
    List<FileNode> findByFileNameContainingIgnoreCase(String keyword);
    List<FileNode> findByOrgIdAndFileNameContainingIgnoreCase(String orgId, String keyword);
    List<FileNode> findByFilePath(String filePath);
}
