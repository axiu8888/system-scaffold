package com.hsrg.scaffold.filedesk.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "hs_file_property")
@Data
public class Propertie {

    @Id
    @Column(name = "propertie_key", length = 128)
    private String propertieKey;

    @Column(name = "propertie_value", columnDefinition = "TEXT")
    private String propertieValue;

}
