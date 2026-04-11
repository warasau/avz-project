package org.example.avz_project.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "license_history")
public class LicenseHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "license_id", nullable = false)
    private License license;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LicenseHistoryStatus status;

    @Column(name = "date", nullable = false, updatable = false)
    private LocalDateTime date;

    @Column(length = 512)
    private String description;

    @PrePersist
    protected void onCreate() {
        if (this.date == null) { this.date = LocalDateTime.now(); }
    }
}