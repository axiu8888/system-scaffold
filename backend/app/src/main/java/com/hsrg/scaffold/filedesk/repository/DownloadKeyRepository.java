package com.hsrg.scaffold.filedesk.repository;

import com.hsrg.scaffold.filedesk.entity.DownloadKey;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DownloadKeyRepository extends JpaRepository<DownloadKey, String> {
}
