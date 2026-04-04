package org.example.avz_project.dto.signature;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class SignatureRequestDto {
    @NotBlank(message = "Threat name is required")
    private String threatName;

    @NotBlank(message = "First bytes hex is required")
    @Pattern(regexp = "^[0-9a-fA-F]+$", message = "First bytes must be a valid HEX string")
    private String firstBytesHex;

    @NotBlank(message = "Remainder hash hex is required")
    @Pattern(regexp = "^[0-9a-fA-F]+$", message = "Remainder hash must be a valid HEX string")
    private String remainderHashHex;

    @Min(value = 0, message = "Remainder length must be >= 0")
    private long remainderLength;

    @NotBlank(message = "File type is required")
    private String fileType;

    @Min(value = 0, message = "Offset start must be >= 0")
    private long offsetStart;

    @NotNull(message = "Offset end is required")
    private Long offsetEnd;
}