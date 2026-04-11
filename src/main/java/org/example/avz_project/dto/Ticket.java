package org.example.avz_project.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class Ticket {
    private LocalDateTime serverDate;

    private Long ticketLifetimeSeconds;

    private LocalDateTime licenseCreationDate;
    private LocalDateTime licenseExpirationDate;

    private Long userId;
    private Long deviceId;

    private boolean isBlocked;
}