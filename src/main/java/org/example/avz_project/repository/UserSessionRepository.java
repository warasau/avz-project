package org.example.avz_project.repository;

import org.example.avz_project.model.SessionStatus;
import org.example.avz_project.model.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
    Optional<UserSession> findByRefreshToken(String refreshToken);
    List<UserSession> findAllByUserIdAndStatus(Long userId, SessionStatus status);
}