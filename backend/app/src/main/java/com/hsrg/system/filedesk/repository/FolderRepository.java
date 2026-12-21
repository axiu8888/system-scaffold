package com.hsrg.system.filedesk.repository;

import com.hsrg.system.filedesk.entity.Folder;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * 文件夹的数据访问接口。
 */
public interface FolderRepository extends JpaRepository<Folder, String> {
    List<Folder> findByFolderParentOrderByFolderNameAsc(String parent);
    List<Folder> findByFolderParentOrderByFolderNameAsc(String parent, Pageable pageable);
    long countByFolderParent(String parent);
    Optional<Folder> findFirstByFolderParentAndFolderName(String parent, String name);
    List<Folder> findByFolderNameContainingIgnoreCase(String keyword);
    List<Folder> findByOrgIdAndFolderNameContainingIgnoreCase(String orgId, String keyword);

    java.util.Optional<Folder> findByOrgIdAndFolderName(String orgId, String folderName);
    List<Folder> findByFolderParentIsNull();
    java.util.Optional<Folder> findFirstByOrgIdAndFolderParentIsNull(String orgId);
}
