package org.example.avz_project.dto;

import lombok.Data;

@Data
public class ProductUpdateRequest {
    private String name;
    private Boolean blocked;
}