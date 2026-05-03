package org.example.avz_project.controller;

import jakarta.validation.Valid;
import org.example.avz_project.dto.users.RoleUpdateRequest;
import org.example.avz_project.dto.users.UpdateProfileRequest;
import org.example.avz_project.dto.users.UserProfileResponse;
import org.example.avz_project.dto.users.UserStatusUpdateRequest;
import org.example.avz_project.model.User;
import org.example.avz_project.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserProfileResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(mapToProfileResponse(userService.findById(id)));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllUsers() {
        var users = userService.findAllUsers();
        var profiles = users.stream().map(this::mapToProfileResponse).collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("count", profiles.size());
        response.put("users", profiles);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/roles")
    public ResponseEntity<Map<String, String>> updateRoles(@PathVariable Long id, @RequestBody RoleUpdateRequest request) {
        User updatedUser = userService.assignRoles(id, request.getRoles());

        Map<String, String> response = new HashMap<>();
        response.put("message", "Roles updated successfully for user: " + updatedUser.getUsername());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updateUserStatus(@PathVariable Long id, @Valid @RequestBody UserStatusUpdateRequest request) {
        User updatedUser = userService.updateUserStatus(id, request);
        UserProfileResponse profile = mapToProfileResponse(updatedUser);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "User status updated successfully");
        response.put("profile", profile);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/profile")
    public ResponseEntity<Map<String, Object>> updateUserProfileByAdmin(@PathVariable Long id, @Valid @RequestBody UpdateProfileRequest request) {
        User updatedUser = userService.updateUserProfile(id, request.getEmail(), request.getName());
        UserProfileResponse profile = mapToProfileResponse(updatedUser);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "User profile updated successfully");
        response.put("profile", profile);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/password")
    public ResponseEntity<Map<String, String>> changeUserPasswordByAdmin(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String newPassword = request.get("newPassword");
        if (newPassword == null || newPassword.trim().isEmpty()) throw new IllegalArgumentException("Error: New password is required");

        userService.changePasswordByAdmin(id, newPassword);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Password updated successfully for user ID: " + id);
        return ResponseEntity.ok(response);
    }

    private UserProfileResponse mapToProfileResponse(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .name(user.getName())
                .roles(user.getRoles().stream()
                        .map(Enum::name)
                        .collect(Collectors.toSet()))
                .enabled(user.isEnabled())
                .deleted(user.isDeleted())
                .build();
    }
}