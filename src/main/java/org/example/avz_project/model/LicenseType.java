package org.example.avz_project.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "license_types")
public class LicenseType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private Integer duration;

    @Column(name = "is_renewable", nullable = false)
    private boolean isRenewable = true;

    @Column(length = 512)
    private String description;
}