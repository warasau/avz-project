package org.example.avz_project.repository;

import org.example.avz_project.model.LicenseHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface LicenseHistoryRepository extends JpaRepository<LicenseHistory, Long> {
    @Transactional
    void deleteAllByLicenseId(Long licenseId);
}