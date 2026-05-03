package org.example.avz_project.dto.signature;

import lombok.Data;

@Data
public class SignatureUploadMetadataDto {
    private String threatName;
    private String fileType;
    private Long offsetStart;
    private Long offsetEnd;
}