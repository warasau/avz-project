package org.example.avz_project.dto;

import lombok.Data;

@Data
public class LicenseTypeUpdateRequest {
    private String name;
    private Integer duration;
    private Boolean renewable;
    private String description;
}