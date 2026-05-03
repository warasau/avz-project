package org.example.avz_project.repository;

import org.example.avz_project.model.License;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LicenseRepository extends JpaRepository<License, Long> {
    Optional<License> findByCode(String code);

    List<License> findAllByTypeId(Long typeId);
}