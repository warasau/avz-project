package org.example.avz_project.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.avz_project.dto.signature.SignatureRequestDto;
import org.example.avz_project.dto.signature.SignatureResponseDto;
import org.example.avz_project.model.MalwareSignatureAudit;
import org.example.avz_project.model.MalwareSignatureHistory;
import org.example.avz_project.service.MalwareSignatureService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/signature")
@RequiredArgsConstructor
public class AdminSignatureController {

    private final MalwareSignatureService signatureService;

    @PostMapping
    public ResponseEntity<SignatureResponseDto> createSignature(@Valid @RequestBody SignatureRequestDto request, Principal principal) {
        SignatureResponseDto created = signatureService.createSignature(request, principal.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SignatureResponseDto> updateSignature(@PathVariable UUID id, @Valid @RequestBody SignatureRequestDto request, Principal principal) {
        SignatureResponseDto updated = signatureService.updateSignature(id, request, principal.getName());

        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSignature(@PathVariable UUID id, Principal principal) {
        signatureService.deleteSignature(id, principal.getName());

        return ResponseEntity.noContent().build(); // Возвращаем 204 No Content по ТЗ
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<MalwareSignatureHistory>> getHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(signatureService.getHistory(id));
    }

    @GetMapping("/{id}/audit")
    public ResponseEntity<List<MalwareSignatureAudit>> getAudit(@PathVariable UUID id) {
        return ResponseEntity.ok(signatureService.getAudit(id));
    }
}