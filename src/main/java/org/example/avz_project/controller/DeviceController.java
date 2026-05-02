package org.example.avz_project.controller;

import lombok.RequiredArgsConstructor;
import org.example.avz_project.dto.DeviceResponseDto;
import org.example.avz_project.repository.DeviceRepository;
import org.example.avz_project.service.DeviceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceRepository deviceRepository;
    private final DeviceService deviceService;

    @GetMapping
    public ResponseEntity<List<DeviceResponseDto>> getAllDevices() {
        List<DeviceResponseDto> dtos = deviceRepository.findAll().stream().map(device -> {
            DeviceResponseDto dto = new DeviceResponseDto();
            dto.setId(device.getId());
            dto.setName(device.getName());
            dto.setMacAddress(device.getMacAddress());
            dto.setUserId(device.getUser().getId());
            return dto;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDevice(@PathVariable Long id) {
        deviceService.deleteDevice(id);

        return ResponseEntity.ok().build();
    }
}