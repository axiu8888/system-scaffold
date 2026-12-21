package com.hsrg.system.filedesk.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.Instant;

/**
 * 下载密钥实体：对应一个可公开访问的文件下载凭据。
 */
@Entity
@Table(name = "fs_download_key")
@Data
public class DownloadKey {

    @Id
    @Column(name = "download_key", length = 128)
    private String downloadKey;

    @Column(name = "file_id", nullable = false, length = 64)
    private String fileId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "expire_at")
    private Instant expireAt;

}
