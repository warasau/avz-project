package org.example.avz_project.dto.users;

import lombok.Data;

@Data
public class UserStatusUpdateRequest {
    private Boolean enabled;
    private Boolean deleted;
}