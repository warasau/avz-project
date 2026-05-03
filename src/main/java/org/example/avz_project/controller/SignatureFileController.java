package org.example.avz_project.controller;

import lombok.RequiredArgsConstructor;
import org.example.avz_project.dto.signature.SignatureIdsRequestDto;
import org.example.avz_project.dto.signature.SignatureResponseDto;
import org.example.avz_project.dto.signature.SignatureUploadMetadataDto;
import org.example.avz_project.service.MalwareSignatureService;
import org.example.avz_project.service.MinioStorageService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/signature-files")
@RequiredArgsConstructor
public class SignatureFileController {

    private final MalwareSignatureService signatureService;
    private final MinioStorageService minioStorageService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SignatureResponseDto> uploadFileAndCalculateSignature(
            @RequestPart("file") MultipartFile file,
            @RequestPart(value = "metadata", required = false) SignatureUploadMetadataDto metadata, Principal principal) throws Exception {

        SignatureResponseDto response = signatureService.uploadAndCalculateSignature(file, metadata, principal.getName());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/presigned-urls")
    public ResponseEntity<Map<UUID, String>> getPreSignedUrls(@RequestBody SignatureIdsRequestDto request) {
        Map<UUID, String> urls = new HashMap<>();

        for (UUID id : request.getIds()) {
            String url = minioStorageService.getPreSignedUrl(id.toString());
            urls.put(id, url);
        }

        return ResponseEntity.ok(urls);
    }
}