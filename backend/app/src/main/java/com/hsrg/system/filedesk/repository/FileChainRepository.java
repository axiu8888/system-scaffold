package com.hsrg.system.filedesk.repository;

import com.hsrg.system.filedesk.entity.FileChain;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 链式分享的数据访问接口。
 */
public interface FileChainRepository extends JpaRepository<FileChain, String> {
}
