package org.example.avz_project.service;

import lombok.RequiredArgsConstructor;
import org.example.avz_project.dto.LicenseTypeUpdateRequest;
import org.example.avz_project.model.License;
import org.example.avz_project.model.LicenseType;
import org.example.avz_project.repository.LicenseRepository;
import org.example.avz_project.repository.LicenseTypeRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LicenseTypeService {

    private final LicenseTypeRepository licenseTypeRepository;
    private final LicenseRepository licenseRepository;
    private final LicenseService licenseService;

    public LicenseType createType(LicenseType type) {
        try {
            return licenseTypeRepository.save(type);
        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityViolationException("Error: Cannot create license type due to constraint violation");
        }
    }

    public List<LicenseType> getAllTypes() {
        return licenseTypeRepository.findAll();
    }

    @Transactional
    public LicenseType updateType(Long id, LicenseTypeUpdateRequest request) {
        LicenseType type = licenseTypeRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Error: License Type not found"));

        boolean isModified = false;
        if (request.getName() != null) {
            if (request.getName().trim().isEmpty()) throw new IllegalArgumentException("Error: License type name cannot be empty");
            type.setName(request.getName());
            isModified = true;
        }
        if (request.getDuration() != null) {
            if (request.getDuration() <= 0) throw new IllegalArgumentException("Error: Duration must be positive");
            type.setDuration(request.getDuration());
            isModified = true;
        }
        if (request.getRenewable() != null) {
            type.setRenewable(request.getRenewable());
            isModified = true;
        }
        if (request.getDescription() != null) {
            type.setDescription(request.getDescription());
            isModified = true;
        }
        if (!isModified) throw new IllegalArgumentException("Error: No fields to update provided");

        return licenseTypeRepository.save(type);
    }

    @Transactional
    public void deleteType(Long id) {
        try {
            if (!licenseTypeRepository.existsById(id)) {
                throw new IllegalArgumentException("Error: License Type not found");
            }

            List<License> licenses = licenseRepository.findAllByTypeId(id);
            for (License license : licenses) {
                licenseService.deleteLicense(license.getId());
            }
            licenseTypeRepository.deleteById(id);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityViolationException("Error: Cannot delete license type because it is referenced by other records");
        }
    }
}