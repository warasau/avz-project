package org.example.avz_project.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.avz_project.dto.license.LicenseActivateRequest;
import org.example.avz_project.dto.license.LicenseRequest;
import org.example.avz_project.dto.TicketResponse;
import org.example.avz_project.service.LicenseService;
import org.example.avz_project.service.SigningService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/client/licenses")
@RequiredArgsConstructor
public class ClientLicenseController {

    private final LicenseService licenseService;
    private final SigningService signingService;

    @PostMapping("/activate")
    public ResponseEntity<TicketResponse> activateLicense(@Valid @RequestBody LicenseActivateRequest request, Principal principal) {
        return ResponseEntity.ok(licenseService.activateLicense(request, principal.getName()));
    }

    @PostMapping("/renew")
    public ResponseEntity<TicketResponse> renewLicense(@Valid @RequestBody LicenseRequest request, Principal principal) {
        return ResponseEntity.ok(licenseService.renewLicense(request, principal.getName()));
    }

    @PostMapping("/check")
    public ResponseEntity<TicketResponse> checkLicense(@Valid @RequestBody LicenseRequest request) {
        return ResponseEntity.ok(licenseService.checkLicense(request));
    }

    @PostMapping("/verify-ticket")
    public ResponseEntity<?> verifyTicket(@RequestBody TicketResponse response) {
        boolean isValid = signingService.verifyPayload(response.getTicket(), response.getSignature());

        if (isValid) return ResponseEntity.ok(Map.of("valid", true));
        else return ResponseEntity.status(400).body(Map.of("valid", false));
    }
}