package org.example.avz_project.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserStatusUpdateRequest {
    private Boolean enabled;
    private Boolean deleted;
}