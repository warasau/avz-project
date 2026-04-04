package org.example.avz_project.dto.license;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LicenseCreateRequest {
    private Long productId;

    @NotNull(message = "License Type ID is required")
    private Long typeId;

    @NotNull(message = "Owner ID is required")
    private Long ownerId;

    @NotNull(message = "Device count is required")
    @Min(value = 1, message = "Device count must be at least 1")
    private Integer deviceCount;

    private String description;
}