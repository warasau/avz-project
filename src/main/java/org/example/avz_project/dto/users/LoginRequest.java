package org.example.avz_project.dto.users;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
}