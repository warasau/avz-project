package org.example.avz_project.dto.signature;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;
import java.util.UUID;

@Data
public class SignatureIdsRequestDto {
    @NotEmpty(message = "IDs list cannot be empty")
    private List<UUID> ids;
}