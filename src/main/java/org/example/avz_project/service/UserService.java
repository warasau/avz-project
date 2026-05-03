package org.example.avz_project.service;

import org.example.avz_project.dto.users.RegisterRequestDto;
import org.example.avz_project.dto.users.UserStatusUpdateRequest;
import org.example.avz_project.model.Role;
import org.example.avz_project.model.SessionStatus;
import org.example.avz_project.model.User;
import org.example.avz_project.model.UserSession;
import org.example.avz_project.repository.UserRepository;
import org.example.avz_project.repository.UserSessionRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserSessionRepository userSessionRepository;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, UserSessionRepository userSessionRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userSessionRepository = userSessionRepository;
    }

    @Transactional
    public User registerUser(RegisterRequestDto request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) throw new IllegalStateException("Error: Username already exists");
        if (request.getEmail() != null && !request.getEmail().isEmpty() && userRepository.findByEmail(request.getEmail()).isPresent()) throw new IllegalStateException("Error: Email already exists");

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        if (request.getEmail() != null && !request.getEmail().isEmpty()) user.setEmail(request.getEmail());
        if (request.getName() != null && !request.getName().isEmpty()) user.setName(request.getName());

        user.setRoles(Set.of(Role.ROLE_USER));
        user.setEnabled(true);
        user.setDeleted(false);
        user.setPassChangeDate(LocalDateTime.now());

        return userRepository.save(user);
    }

    @Transactional
    public User assignRoles(Long userId, Set<Role> newRoles) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("Error: User not found"));
        user.setRoles(newRoles);

        return userRepository.save(user);
    }

    @Transactional
    public User setUserStatus(Long userId, boolean isEnabled) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("Error: User not found"));
        user.setEnabled(isEnabled);

        if (!isEnabled) {
            List<UserSession> activeSessions = userSessionRepository.findAllByUserIdAndStatus(userId, SessionStatus.ACTIVE);
            activeSessions.forEach(session -> session.setStatus(SessionStatus.CLOSED));
            userSessionRepository.saveAll(activeSessions);
        }

        return userRepository.save(user);
    }

    @Transactional
    public User updateUserStatus(Long userId, UserStatusUpdateRequest request) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("Error: User not found"));

        boolean isModified = false;

        if (request.getEnabled() != null && user.isEnabled() != request.getEnabled()) {
            user.setEnabled(request.getEnabled());
            isModified = true;

            if (!request.getEnabled()) {
                List<UserSession> activeSessions = userSessionRepository.findAllByUserIdAndStatus(userId, SessionStatus.ACTIVE);
                if (!activeSessions.isEmpty()) {
                    activeSessions.forEach(session -> session.setStatus(SessionStatus.CLOSED));
                    userSessionRepository.saveAll(activeSessions);
                }
            }
        }

        if (request.getDeleted() != null && user.isDeleted() != request.getDeleted()) {
            user.setDeleted(request.getDeleted());
            isModified = true;
            if (request.getDeleted()) user.setEnabled(false);
        }
        if (isModified) user = userRepository.saveAndFlush(user);

        return user;
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Error: User not found"));
        user.setDeleted(true);
        user.setEnabled(false);

        userRepository.save(user);
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("Error: User not found with username: " + username));
    }

    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        User user = findByUsername(username);
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) throw new IllegalArgumentException("Error: Wrong old password");

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPassChangeDate(LocalDateTime.now());

        userRepository.save(user);
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Error: User not found with id: " + id));
    }

    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public User updateUserProfile(Long userId, String email, String name) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("Error: User not found"));

        if (email != null && !email.isEmpty()) {
            if (userRepository.findByEmail(email).isPresent() && !user.getEmail().equals(email)) throw new IllegalStateException("Error: Email already exists");
            user.setEmail(email);
        }
        if (name != null && !name.isEmpty()) user.setName(name);

        return userRepository.save(user);
    }

    @Transactional
    public void changePasswordByAdmin(Long userId, String newPassword) {
        User user = findById(userId);
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPassChangeDate(LocalDateTime.now());

        userRepository.save(user);
    }
}