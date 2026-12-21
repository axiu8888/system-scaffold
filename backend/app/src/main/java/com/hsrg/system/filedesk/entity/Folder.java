package com.hsrg.system.filedesk.entity;

import com.hsrg.system.filedesk.util.SecurityUtils;
import jakarta.persistence.*;
import lombok.Data;

/**
 * 文件夹实体：支持层级（parent）与访问约束，按机构隔离。
 */
@Entity
@Table(name = "fs_folder")
@Data
public class Folder {

    @Id
    @Column(name = "folder_id", length = 64)
    private String folderId;

    @Column(name = "folder_name", nullable = false)
    private String folderName;

    @Column(name = "folder_creation_date", nullable = false, length = 32)
    private String folderCreationDate;

    @Column(name = "folder_creator", nullable = false, length = 128)
    private String folderCreator;

    @Column(name = "folder_parent", length = 64)
    private String folderParent;

    @Column(name = "folder_constraint", nullable = false)
    private Integer folderConstraint = 0;

    @Column(name = "org_id", nullable = false, length = 32)
    private String orgId;

    @PrePersist
    public void fillOrg() {
        if (orgId == null || orgId.isBlank()) {
            orgId = SecurityUtils.currentOrgId();
        }
    }

    public boolean isOrgRoot() {
        return folderParent == null || folderParent.isBlank();
    }

}
