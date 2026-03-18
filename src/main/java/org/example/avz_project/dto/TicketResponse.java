package org.example.avz_project.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TicketResponse {
    private Ticket ticket;

    private String signature; // tmp, lab-3
}