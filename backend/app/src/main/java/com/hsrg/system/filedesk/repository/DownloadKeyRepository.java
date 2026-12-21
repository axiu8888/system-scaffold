package com.hsrg.system.filedesk.repository;

import com.hsrg.system.filedesk.entity.DownloadKey;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 下载密钥的数据访问接口。
 */
public interface DownloadKeyRepository extends JpaRepository<DownloadKey, String> {
}
