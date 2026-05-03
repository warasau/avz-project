package org.example.avz_project.dto.users;

import org.example.avz_project.model.Role;
import java.util.Set;
import lombok.Data;

@Data
public class RoleUpdateRequest {
    private Set<Role> roles;
}