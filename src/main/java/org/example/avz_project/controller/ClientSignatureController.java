package org.example.avz_project.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.avz_project.dto.signature.SignatureIdsRequestDto;
import org.example.avz_project.dto.signature.SignatureResponseDto;
import org.example.avz_project.service.MalwareSignatureService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/client/signature")
@RequiredArgsConstructor
public class ClientSignatureController {

    private final MalwareSignatureService signatureService;

    @GetMapping
    public ResponseEntity<List<SignatureResponseDto>> getAllActualSignatures() {
        return ResponseEntity.ok(signatureService.getAllActual());
    }

    // ?since=2026-04-01T12:00:00Z
    @GetMapping("/increment")
    public ResponseEntity<List<SignatureResponseDto>> getIncrement(@RequestParam("since") Instant since) {
        return ResponseEntity.ok(signatureService.getIncrement(since));
    }

    @PostMapping("/by-ids")
    public ResponseEntity<List<SignatureResponseDto>> getSignaturesByIds(@Valid @RequestBody SignatureIdsRequestDto request) {
        return ResponseEntity.ok(signatureService.getByIds(request.getIds()));
    }
}