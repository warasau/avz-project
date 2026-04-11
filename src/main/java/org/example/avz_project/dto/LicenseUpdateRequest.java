package org.example.avz_project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LicenseUpdateRequest {
    private String description;

    @Min(value = 1, message = "Error: Device count must be at least 1")
    private Integer deviceCount;

    private Boolean blocked;
}