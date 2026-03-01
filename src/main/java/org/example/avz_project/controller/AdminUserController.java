package org.example.avz_project.controller;

import org.example.avz_project.dto.RoleUpdateRequest;
import org.example.avz_project.model.User;
import org.example.avz_project.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/{id}/roles")
    public ResponseEntity<?> updateRoles(@PathVariable Long id, @RequestBody RoleUpdateRequest request) {
        try {
            User updatedUser = userService.assignRoles(id, request.getRoles());
            return ResponseEntity.ok("Roles updated successfully for user: " + updatedUser.getUsername());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestParam boolean enabled) {
        try {
            User updatedUser = userService.setUserStatus(id, enabled);
            String status = enabled ? "unblocked" : "blocked";
            return ResponseEntity.ok("User " + updatedUser.getUsername() + " successfully " + status);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}