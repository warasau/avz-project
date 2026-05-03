package org.example.avz_project.repository;

import org.example.avz_project.model.DeviceLicense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface DeviceLicenseRepository extends JpaRepository<DeviceLicense, Long> {
    long countByLicenseId(Long licenseId);
    boolean existsByLicenseIdAndDeviceId(Long licenseId, Long deviceId);
    List<DeviceLicense> findAllByLicenseId(Long licenseId);

    @Transactional
    void deleteAllByLicenseId(Long licenseId);
    @Transactional
    void deleteAllByDeviceId(Long deviceId);
}