package org.example.avz_project.service;

import org.example.avz_project.config.JwtTokenProvider;
import org.example.avz_project.dto.users.LoginRequest;
import org.example.avz_project.dto.users.TokenResponse;
import org.example.avz_project.model.SessionStatus;
import org.example.avz_project.model.User;
import org.example.avz_project.model.UserSession;
import org.example.avz_project.repository.UserRepository;
import org.example.avz_project.repository.UserSessionRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserSessionRepository userSessionRepository;
    private final UserRepository userRepository;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider,
                       UserSessionRepository userSessionRepository,
                       UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userSessionRepository = userSessionRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        User user = userRepository.findByUsername(request.getUsername()).orElseThrow(() -> new IllegalArgumentException("Error: User not found"));

        UserSession session = new UserSession();
        session.setUser(user);
        session.setCreatedAt(LocalDateTime.now());
        session.setExpiresAt(LocalDateTime.now().plusDays(7));
        session.setStatus(SessionStatus.ACTIVE);
        session.setRefreshToken("temp");

        session = userSessionRepository.save(session);

        String accessToken = jwtTokenProvider.createAccessToken(user.getUsername(), user.getRoles(), session.getId());
        String refreshToken = jwtTokenProvider.createRefreshToken(user.getUsername(), session.getId());

        session.setRefreshToken(refreshToken);
        userSessionRepository.save(session);

        return new TokenResponse(accessToken, refreshToken);
    }

    @Transactional(noRollbackFor = SecurityException.class)
    public TokenResponse refreshToken(String oldRefreshToken) {
        if (!jwtTokenProvider.validateToken(oldRefreshToken)) throw new IllegalArgumentException("Error: Invalid refresh token");

        if (!"REFRESH".equals(jwtTokenProvider.getTokenType(oldRefreshToken))) throw new IllegalArgumentException("Error: Token is not a refresh token");

        Long sessionId = jwtTokenProvider.getSessionId(oldRefreshToken);
        UserSession session = userSessionRepository.findById(sessionId).orElseThrow(() -> new IllegalArgumentException("Error: Session not found"));

        if (session.getStatus() != SessionStatus.ACTIVE) throw new IllegalStateException("Error: Session is not active");

        if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
            session.setStatus(SessionStatus.EXPIRED);
            userSessionRepository.save(session);
            throw new IllegalStateException("Error: Session expired");
        }

        if (!session.getRefreshToken().equals(oldRefreshToken)) {
            session.setStatus(SessionStatus.CLOSED);
            userSessionRepository.save(session);
            throw new SecurityException("Error: Refresh token reuse detected. Session closed.");
        }

        User user = session.getUser();
        String newAccessToken = jwtTokenProvider.createAccessToken(user.getUsername(), user.getRoles(), session.getId());
        String newRefreshToken = jwtTokenProvider.createRefreshToken(user.getUsername(), session.getId());

        session.setRefreshToken(newRefreshToken);
        session.setExpiresAt(LocalDateTime.now().plusDays(7));
        userSessionRepository.save(session);

        return new TokenResponse(newAccessToken, newRefreshToken);
    }
}