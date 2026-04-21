package org.example.avz_project.dto.signature;

import lombok.Data;
import java.time.Instant;
import java.util.UUID;

@Data
public class SignatureResponseDto {
    private UUID id;
    private String threatName;
    private String firstBytesHex;
    private String remainderHashHex;
    private long remainderLength;
    private String fileType;
    private long offsetStart;
    private long offsetEnd;
    private Instant updatedAt;
    private String status;
    private String digitalSignatureBase64;
}