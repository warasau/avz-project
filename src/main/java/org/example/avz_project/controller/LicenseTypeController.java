package org.example.avz_project.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.avz_project.dto.LicenseTypeUpdateRequest;
import org.example.avz_project.model.LicenseType;
import org.example.avz_project.service.LicenseTypeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/license-types")
@RequiredArgsConstructor
public class LicenseTypeController {
    private final LicenseTypeService licenseTypeService;

    @PostMapping
    public ResponseEntity<LicenseType> createType(@Valid @RequestBody LicenseType type) {
        return ResponseEntity.ok(licenseTypeService.createType(type));
    }

    @GetMapping
    public ResponseEntity<Iterable<LicenseType>> getAllTypes() {
        return ResponseEntity.ok(licenseTypeService.getAllTypes());
    }

    @PutMapping("/{id}")
    public ResponseEntity<LicenseType> updateType(@PathVariable Long id, @Valid @RequestBody LicenseTypeUpdateRequest request) {
        return ResponseEntity.ok(licenseTypeService.updateType(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteType(@PathVariable Long id) {
        licenseTypeService.deleteType(id);

        return ResponseEntity.ok().build();
    }
}