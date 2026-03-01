package org.example.avz_project.service;

import org.example.avz_project.dto.RegisterRequestDto;
import org.example.avz_project.model.Role;
import org.example.avz_project.model.SessionStatus;
import org.example.avz_project.model.User;
import org.example.avz_project.model.UserSession;
import org.example.avz_project.repository.UserRepository;
import org.example.avz_project.repository.UserSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserSessionRepository userSessionRepository;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, UserSessionRepository userSessionRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userSessionRepository = userSessionRepository;
    }

    public User registerUser(RegisterRequestDto request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new IllegalStateException("Username already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoles(Set.of(Role.ROLE_USER));

        return userRepository.save(user);
    }

    public User assignRoles(Long userId, Set<Role> newRoles) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setRoles(newRoles);
        return userRepository.save(user);
    }

    @Transactional
    public User setUserStatus(Long userId, boolean isEnabled) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setEnabled(isEnabled);

        // Если пользователя блокируют, принудительно закрываем все его сессии
        if (!isEnabled) {
            List<UserSession> activeSessions = userSessionRepository.findAllByUserIdAndStatus(userId, SessionStatus.ACTIVE);
            activeSessions.forEach(session -> session.setStatus(SessionStatus.CLOSED));
            userSessionRepository.saveAll(activeSessions);
        }

        return userRepository.save(user);
    }
}