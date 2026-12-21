package com.hsrg.system.filedesk.entity;

import com.hsrg.system.filedesk.util.SecurityUtils;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * 文件节点实体：记录一个文件在网盘中的元信息（名称、大小、存储路径、所属文件夹、机构）。
 */
@Entity
@Table(name = "fs_file_node")
@Data
public class FileNode {

    @Id
    @Column(name = "file_id", length = 64)
    private String fileId;

    @Column(name = "file_name", nullable = false, length = 512)
    private String fileName;

    @Column(name = "file_size", nullable = false, length = 64)
    private String fileSize;

    @Column(name = "file_parent_folder", nullable = false, length = 64)
    private String fileParentFolder;

    @Column(name = "file_creation_date", nullable = false, length = 32)
    private String fileCreationDate;

    @Column(name = "file_creator", nullable = false, length = 128)
    private String fileCreator;

    @Column(name = "file_path", nullable = false, length = 512)
    private String filePath;

    @Column(name = "org_id", nullable = false, length = 32)
    private String orgId;

    @PrePersist
    public void fillOrg() {
        if (orgId == null || orgId.isBlank()) {
            orgId = SecurityUtils.currentOrgId();
        }
    }

}
