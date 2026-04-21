package org.example.avz_project.service;

import lombok.RequiredArgsConstructor;
import org.example.avz_project.repository.DeviceLicenseRepository;
import org.example.avz_project.repository.DeviceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final DeviceLicenseRepository deviceLicenseRepository;

    @Transactional
    public void deleteDevice(Long id) {
        if (!deviceRepository.existsById(id)) throw new IllegalArgumentException("Error: Device not found");
        deviceLicenseRepository.deleteAllByDeviceId(id);
        deviceRepository.deleteById(id);
    }
}