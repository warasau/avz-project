package org.example.avz_project.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.avz_project.binary.BinaryExportService;
import org.example.avz_project.binary.MultipartMixedResponseFactory;
import org.example.avz_project.dto.signature.SignatureIdsRequestDto;
import org.example.avz_project.model.MalwareSignature;
import org.example.avz_project.model.SignatureStatus;
import org.example.avz_project.repository.MalwareSignatureRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/client/binary-signatures")
@RequiredArgsConstructor
public class BinarySignatureController {

    private final MalwareSignatureRepository signatureRepository;
    private final BinaryExportService binaryExportService;
    private final MultipartMixedResponseFactory multipartFactory;

    // 1 - Full, 2 - Increment, 3 - By Ids
    @GetMapping("/full")
    public ResponseEntity<MultiValueMap<String, Object>> getFullDatabase() {
        List<MalwareSignature> signatures = signatureRepository.findAllByStatus(SignatureStatus.ACTUAL);

        byte[][] packageBytes = binaryExportService.createBinaryPackage(signatures, 1, -1L);
        return multipartFactory.create(packageBytes[0], packageBytes[1]);
    }

    @GetMapping("/increment")
    public ResponseEntity<MultiValueMap<String, Object>> getIncrement(@RequestParam("since") Instant since) {
        if (since == null) throw new IllegalArgumentException("Parameter 'since' is required");

        List<MalwareSignature> signatures = signatureRepository.findAllByUpdatedAtAfter(since);

        byte[][] packageBytes = binaryExportService.createBinaryPackage(signatures, 2, since.toEpochMilli());
        return multipartFactory.create(packageBytes[0], packageBytes[1]);
    }

    @PostMapping("/by-ids")
    public ResponseEntity<MultiValueMap<String, Object>> getByIds(@Valid @RequestBody SignatureIdsRequestDto request) {
        List<MalwareSignature> signatures = signatureRepository.findAllByIdIn(request.getIds());

        byte[][] packageBytes = binaryExportService.createBinaryPackage(signatures, 3, -1L);
        return multipartFactory.create(packageBytes[0], packageBytes[1]);
    }
}