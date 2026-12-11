package com.hsrg.system.filedesk.repository;

import com.hsrg.system.filedesk.entity.DownloadKey;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DownloadKeyRepository extends JpaRepository<DownloadKey, String> {
}
