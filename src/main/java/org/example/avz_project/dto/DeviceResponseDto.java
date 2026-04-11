package org.example.avz_project.dto;

import lombok.Data;

@Data
public class DeviceResponseDto {
    private Long id;
    private String name;
    private String macAddress;
    private Long userId;
}