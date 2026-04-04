package org.example.avz_project.dto.license;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LicenseResponseDto {
    private Long id;

    @NotBlank(message = "License code is required")
    private String code;

    @NotNull(message = "Product is required")
    private Long productId;

    @NotNull(message = "License type is required")
    private Long typeId;

    @NotNull(message = "Owner is required")
    private Long ownerId;

    private Long userId;

    private LocalDateTime creationDate;

    private LocalDateTime endingDate;

    private boolean blocked;

    @NotNull(message = "Device count is required")
    @Min(value = 1, message = "Device count must be at least 1 devise")
    private Integer deviceCount;

    private String description;
}