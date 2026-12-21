package com.hsrg.system.filedesk.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * 文件扩展属性实体：以键值对形式存储文件的附加属性。
 */
@Entity
@Table(name = "fs_file_property")
@Data
public class Propertie {

    @Id
    @Column(name = "propertie_key", length = 128)
    private String propertieKey;

    @Column(name = "propertie_value", columnDefinition = "TEXT")
    private String propertieValue;

}
