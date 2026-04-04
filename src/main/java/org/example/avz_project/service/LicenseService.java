package org.example.avz_project.service;

import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.binary.Base32;
import org.example.avz_project.dto.*;
import org.example.avz_project.dto.license.*;
import org.example.avz_project.model.*;
import org.example.avz_project.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LicenseService {

    private final LicenseRepository licenseRepository;
    private final ProductRepository productRepository;
    private final DeviceRepository deviceRepository;
    private final DeviceLicenseRepository deviceLicenseRepository;
    private final LicenseTypeRepository licenseTypeRepository;
    private final UserRepository userRepository;
    private final LicenseHistoryRepository historyRepository;
    private final SigningService signingService;

    private static final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public LicenseResponseDto createLicense(LicenseCreateRequest request, String creatorUsername) {
        Product product = productRepository.findById(request.getProductId()).orElseThrow(() -> new IllegalArgumentException("Error: Product not found"));
        if (product.isBlocked()) throw new IllegalStateException("Error: Cannot create license for a blocked product.");

        LicenseType type = licenseTypeRepository.findById(request.getTypeId()).orElseThrow(() -> new IllegalArgumentException("Error: License Type not found"));

        User owner = userRepository.findById(request.getOwnerId()).orElseThrow(() -> new IllegalArgumentException("Error: Owner user not found"));
        if (!owner.isEnabled() || owner.isDeleted()) throw new IllegalStateException("Error: Owner user is blocked or deleted.");
        User creator = userRepository.findByUsername(creatorUsername).orElseThrow(() -> new IllegalArgumentException("Error: Creator user not found"));

        License license = new License();
        license.setCode(generateUniqueCode());
        license.setProduct(product);
        license.setType(type);
        license.setOwner(owner);
        license.setDeviceCount(request.getDeviceCount());
        license.setDescription(request.getDescription());
        license.setBlocked(false);
        license.setCreationDate(LocalDateTime.now());
        license.setEndingDate(LocalDateTime.now().plusDays(type.getDuration()));

        License savedLicense = licenseRepository.save(license);

        LicenseHistory history = new LicenseHistory();
        history.setLicense(savedLicense);
        history.setUser(creator);
        history.setStatus(LicenseHistoryStatus.CREATED);
        history.setDate(LocalDateTime.now());
        history.setDescription("License generated. " + request.getDescription());
        historyRepository.save(history);

        return mapToDto(savedLicense);
    }

    @Transactional
    public TicketResponse activateLicense(LicenseActivateRequest request, String username) {
        License license = licenseRepository.findByCode(request.getCode()).orElseThrow(() -> new IllegalArgumentException("Error: No valid activation code."));
        if (license.isBlocked()) throw new IllegalStateException("Error: The license is blocked by administrator.");
        if (license.getProduct().isBlocked()) throw new IllegalStateException("Error: Product is blocked.");
        if (license.getEndingDate() != null && license.getEndingDate().isBefore(LocalDateTime.now())) throw new IllegalStateException("Error: The license has expired.");

        User currentUser = userRepository.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("Error: User not found."));
        if (license.getUser() == null) license.setUser(currentUser);
        else if (!license.getUser().getId().equals(currentUser.getId())) throw new IllegalStateException("Error:The license is already linked to another account.");

        Device device = deviceRepository.findByMacAddress(request.getMacAddress()).orElse(null);
        if (device != null) {
            boolean isAlreadyLinked = deviceLicenseRepository.existsByLicenseIdAndDeviceId(license.getId(), device.getId());
            if (isAlreadyLinked) throw new IllegalStateException("Warning: The license is ALREADY activated on this device (" + request.getMacAddress() + ").");
        }
        long currentDeviceCount = deviceLicenseRepository.countByLicenseId(license.getId());
        if (currentDeviceCount >= license.getDeviceCount()) throw new IllegalStateException("Error: Device limit reached. Acceptable: " + license.getDeviceCount() + ", already activated: " + currentDeviceCount);

        if (device == null) {
            device = new Device();
            device.setMacAddress(request.getMacAddress());
            device.setName(request.getDeviceName());
            device.setUser(currentUser);
            device = deviceRepository.save(device);
        }

        DeviceLicense deviceLicense = new DeviceLicense();
        deviceLicense.setLicense(license);
        deviceLicense.setDevice(device);
        deviceLicenseRepository.save(deviceLicense);

        LicenseHistory history = new LicenseHistory();
        history.setLicense(license);
        history.setUser(currentUser);
        history.setStatus(LicenseHistoryStatus.ACTIVATED);
        history.setDescription("Activation on a new device: " + device.getName());
        historyRepository.save(history);

        licenseRepository.save(license);

        Ticket ticket = Ticket.builder()
                .serverDate(LocalDateTime.now())
                .ticketLifetimeSeconds(3600L)
                .licenseCreationDate(license.getCreationDate())
                .licenseExpirationDate(license.getEndingDate())
                .userId(currentUser.getId())
                .deviceId(device.getId())
                .isBlocked(license.isBlocked())
                .build();

        return buildSignedTicketResponse(ticket);
    }

    @Transactional(readOnly = true)
    public TicketResponse checkLicense(LicenseRequest request) {
        License license = licenseRepository.findByCode(request.getCode()).orElseThrow(() -> new IllegalArgumentException("Error: Invalid activation code."));
        if (license.isBlocked()) throw new IllegalStateException("Error: License is blocked.");
        if (license.getEndingDate() != null && license.getEndingDate().isBefore(LocalDateTime.now())) throw new IllegalStateException("Error: License has expired.");

        Device device = deviceRepository.findByMacAddress(request.getMacAddress()).orElseThrow(() -> new IllegalStateException("Error: Device not found. Please activate license first."));
        boolean isLinked = deviceLicenseRepository.existsByLicenseIdAndDeviceId(license.getId(), device.getId());
        if (!isLinked) throw new IllegalStateException("Error: This license is not activated on this device.");

        Ticket ticket = Ticket.builder()
                .serverDate(LocalDateTime.now())
                .ticketLifetimeSeconds(3600L)
                .licenseCreationDate(license.getCreationDate())
                .licenseExpirationDate(license.getEndingDate())
                .userId(license.getUser().getId())
                .deviceId(device.getId())
                .isBlocked(license.isBlocked())
                .build();

        return buildSignedTicketResponse(ticket);
    }

    @Transactional
    public TicketResponse renewLicense(LicenseRequest request, String username) {
        License license = licenseRepository.findByCode(request.getCode()).orElseThrow(() -> new IllegalArgumentException("Error: License with code " + request.getCode() + " not found."));

        Device device = deviceRepository.findByMacAddress(request.getMacAddress()).orElseThrow(() -> new IllegalStateException("Error: Device with MAC " + request.getMacAddress() + " is not registered."));
        boolean isLinked = deviceLicenseRepository.existsByLicenseIdAndDeviceId(license.getId(), device.getId());
        if (!isLinked) throw new IllegalStateException("Error: Cannot renew: This device is not linked to the specified license.");
        if (!license.getType().isRenewable()) throw new IllegalStateException("Error: This license type cannot be renewed.");
        if (license.isBlocked() || license.getProduct().isBlocked()) throw new IllegalStateException("Error: Cannot renew a blocked license or product.");

        User currentUser = userRepository.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("Error: User not found"));
        if (!license.getUser().getId().equals(currentUser.getId())) throw new IllegalStateException("Error: Only the user who activated the license can renew it.");

        LocalDateTime newEndDate;
        if (license.getEndingDate() != null && license.getEndingDate().isBefore(LocalDateTime.now())) {
            newEndDate = LocalDateTime.now().plusDays(license.getType().getDuration());
        } else {
            newEndDate = license.getEndingDate().plusDays(license.getType().getDuration());
        }
        license.setEndingDate(newEndDate);

        License savedLicense = licenseRepository.save(license);

        LicenseHistory history = new LicenseHistory();
        history.setLicense(savedLicense);
        history.setUser(currentUser);
        history.setStatus(LicenseHistoryStatus.RENEWED);
        history.setDescription("License renewed via client device. New expiration: " + newEndDate);
        historyRepository.save(history);

        Ticket ticket = Ticket.builder()
                .serverDate(LocalDateTime.now())
                .ticketLifetimeSeconds(3600L)
                .licenseCreationDate(savedLicense.getCreationDate())
                .licenseExpirationDate(savedLicense.getEndingDate())
                .userId(currentUser.getId())
                .deviceId(device.getId())
                .isBlocked(savedLicense.isBlocked())
                .build();

        return buildSignedTicketResponse(ticket);
    }

    @Transactional
    public LicenseResponseDto updateLicense(Long id, LicenseUpdateRequest request, String modifierUsername) {
        License license = licenseRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Error: License not found"));

        User modifier = userRepository.findByUsername(modifierUsername).orElseThrow(() -> new IllegalArgumentException("Error: User not found"));

        if (request.getDescription() != null) license.setDescription(request.getDescription());
        if (request.getDeviceCount() != null) license.setDeviceCount(request.getDeviceCount());

        if (request.getBlocked() != null) {
            if (license.isBlocked() != request.getBlocked()) {
                license.setBlocked(request.getBlocked());

                LicenseHistory history = new LicenseHistory();
                history.setLicense(license);
                history.setUser(modifier);
                history.setStatus(request.getBlocked() ? LicenseHistoryStatus.BLOCKED : LicenseHistoryStatus.CHANGED);
                history.setDescription("License block status changed to: " + request.getBlocked());
                historyRepository.save(history);
            }
        }

        return mapToDto(licenseRepository.save(license));
    }

    @Transactional
    public void deleteLicense(Long id) {
        if (!licenseRepository.existsById(id)) throw new IllegalArgumentException("Error: License not found");

        deviceLicenseRepository.deleteAllByLicenseId(id);
        historyRepository.deleteAllByLicenseId(id);
        licenseRepository.deleteById(id);
    }

    // код в формате XXXX-XXXX-XXXX-XXXX
    private String generateUniqueCode() {
        while (true) {
            byte[] randomBytes = new byte[12];
            secureRandom.nextBytes(randomBytes);

            Base32 base32 = new Base32();
            String rawCode = base32.encodeToString(randomBytes).replace("=", "").toUpperCase();
            String code = rawCode.replaceAll("(.{4})(?!$)", "$1-");

            if (licenseRepository.findByCode(code).isEmpty()) { return code; }
        }
    }

    private TicketResponse buildSignedTicketResponse(Ticket ticket) {
        String ticketSignature = signingService.signPayload(ticket);
        return new TicketResponse(ticket, ticketSignature);
    }

    public LicenseResponseDto mapToDto(License license) {
        LicenseResponseDto dto = new LicenseResponseDto();
        dto.setId(license.getId());
        dto.setCode(license.getCode());
        dto.setProductId(license.getProduct().getId());
        dto.setTypeId(license.getType().getId());
        dto.setOwnerId(license.getOwner().getId());
        dto.setUserId(license.getUser() != null ? license.getUser().getId() : null);
        dto.setCreationDate(license.getCreationDate());
        dto.setEndingDate(license.getEndingDate());
        dto.setBlocked(license.isBlocked());
        dto.setDeviceCount(license.getDeviceCount());
        dto.setDescription(license.getDescription());
        return dto;
    }
}