package org.example.avz_project.dto.license;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class LicenseRequest {
    @NotBlank(message = "Activation code is required")
    @Pattern(regexp = "^[A-Z0-9]{4}-[A-Z0-9]{4}-[A-Z0-9]{4}-[A-Z0-9]{4}-[A-Z0-9]{4}$",
            message = "Invalid activation code format. Expected format: XXXX-XXXX-XXXX-XXXX-XXXX")
    private String code;

    @NotBlank(message = "MAC address is required")
    @Pattern(regexp = "^([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})$",
            message = "Invalid MAC address format")
    private String macAddress;
}