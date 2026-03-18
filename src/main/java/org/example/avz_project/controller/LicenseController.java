package org.example.avz_project.controller;

import lombok.RequiredArgsConstructor;
import org.example.avz_project.dto.LicenseCreateRequest;
import org.example.avz_project.dto.LicenseResponseDto;
import org.example.avz_project.dto.LicenseUpdateRequest;
import org.example.avz_project.model.License;
import org.example.avz_project.model.Product;
import org.example.avz_project.repository.LicenseRepository;
import org.example.avz_project.service.LicenseService;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/licenses")
@RequiredArgsConstructor
public class LicenseController {

    private final LicenseService licenseService;
    private final LicenseRepository licenseRepository;

    @GetMapping
    public ResponseEntity<List<LicenseResponseDto>> getAllLicenses() {
        List<LicenseResponseDto> dtos = licenseRepository.findAll().stream().map(licenseService::mapToDto).collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    @PostMapping
    public ResponseEntity<LicenseResponseDto> createLicense(@Valid @RequestBody LicenseCreateRequest request, Principal principal) {
        return ResponseEntity.ok(licenseService.createLicense(request, principal.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LicenseResponseDto> updateLicense(@PathVariable Long id, @Valid @RequestBody LicenseUpdateRequest request, Principal principal) {
        return ResponseEntity.ok(licenseService.updateLicense(id, request, principal.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLicense(@PathVariable Long id) {
        licenseService.deleteLicense(id);

        return ResponseEntity.ok().build();
    }
}