package com.hsrg.system.filedesk.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.Instant;

/**
 * 链式分享实体：对应一个链式分享密钥及其指向的文件。
 */
@Entity
@Table(name = "fs_file_chain")
@Data
public class FileChain {

    @Id
    @Column(name = "chain_key", length = 128)
    private String chainKey;

    @Column(name = "file_id", nullable = false, length = 64)
    private String fileId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "expire_at")
    private Instant expireAt;

}
