package org.example.avz_project.controller;

import org.example.avz_project.dto.users.*;
import org.example.avz_project.model.User;
import org.example.avz_project.service.AuthService;
import org.example.avz_project.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    public AuthController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        TokenResponse tokens = authService.login(request);
        User user = userService.findByUsername(request.getUsername());

        long daysSinceLastChange = ChronoUnit.DAYS.between(user.getPassChangeDate(), LocalDateTime.now());

        if (daysSinceLastChange >= 90) {
            Map<String, Object> responseWithWarning = new HashMap<>();
            responseWithWarning.put("accessToken", tokens.getAccessToken());
            responseWithWarning.put("refreshToken", tokens.getRefreshToken());
            responseWithWarning.put("warning", "Warning: Your password has not been changed for " + daysSinceLastChange + " days. Please update it for security reasons.");
            return ResponseEntity.ok(responseWithWarning);
        }

        return ResponseEntity.ok(tokens);
    }

    @PostMapping("/auth/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody RefreshRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request.getRefreshToken()));
    }

    @PostMapping("/auth/register")
    public ResponseEntity<Map<String, String>> registerUser(@Valid @RequestBody RegisterRequestDto request) {
        userService.registerUser(request);

        Map<String, String> response = new HashMap<>();
        response.put("message", "User registered successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/user/change-password")
    public ResponseEntity<Map<String, String>> changePassword(@RequestBody ChangePasswordRequest request, Principal principal) {
        if (principal == null) throw new IllegalStateException("Error: User not authenticated");

        userService.changePassword(principal.getName(), request.getOldPassword(), request.getNewPassword());

        Map<String, String> response = new HashMap<>();
        response.put("message", "Password updated successfully");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/user/profile")
    public ResponseEntity<UserProfileResponse> getProfile(Principal principal) {
        if (principal == null) throw new IllegalStateException("Error: User not authenticated");

        User user = userService.findByUsername(principal.getName());

        return ResponseEntity.ok(mapToProfileResponse(user));
    }

    @PutMapping("/api/user/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(@Valid @RequestBody UpdateProfileRequest request, Principal principal) {
        if (principal == null) throw new IllegalStateException("Error: User not authenticated");

        User user = userService.findByUsername(principal.getName());
        User updatedUser = userService.updateUserProfile(user.getId(), request.getEmail(), request.getName());
        UserProfileResponse profile = mapToProfileResponse(updatedUser);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Profile updated successfully");
        response.put("profile", profile);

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