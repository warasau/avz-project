package org.example.avz_project.config;

import org.example.avz_project.model.Role;
import org.example.avz_project.model.User;
import org.example.avz_project.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

@Component
public class AdminUserInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.username}")
    private String adminUsername;

    @Value("${admin.password}")
    private String adminPassword;

    @Value("${admin.email:}")
    private String adminEmail;

    @Value("${admin.name:}")
    private String adminName;

    @Autowired
    public AdminUserInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        Optional<User> existingUser = userRepository.findByUsername(adminUsername);

        if (existingUser.isEmpty()) {
            if (adminEmail != null && !adminEmail.isEmpty()) {
                if (userRepository.findByEmail(adminEmail).isPresent()) {
                    System.out.println("WARNING: Cannot create admin user - email '" + adminEmail + "' is already in use.");
                    return;
                }
            }

            User adminUser = new User();
            adminUser.setUsername(adminUsername);
            adminUser.setPassword(passwordEncoder.encode(adminPassword));
            if (adminEmail != null && !adminEmail.isEmpty()) { adminUser.setEmail(adminEmail); }
            if (adminName != null && !adminName.isEmpty()) { adminUser.setName(adminName); }
            adminUser.setRoles(Set.of(Role.ROLE_ADMIN, Role.ROLE_USER));
            adminUser.setEnabled(true);
            adminUser.setDeleted(false);
            adminUser.setPassChangeDate(LocalDateTime.now());

            userRepository.save(adminUser);
            System.out.println("Default admin user created: " + adminUsername);
        } else {
            System.out.println("Admin user '" + adminUsername + "' already exists. Skipping creation.");
        }
    }
}