package com.hsrg.system.filedesk.repository;

import com.hsrg.system.filedesk.entity.Propertie;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 文件扩展属性的数据访问接口。
 */
public interface PropertieRepository extends JpaRepository<Propertie, String> {
}
