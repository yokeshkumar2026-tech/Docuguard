package com.docuguardPlus.auth_service.repository;

import com.docuguardPlus.auth_service.entity.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface UserSessionRepository
        extends JpaRepository<UserSession, Long> {

    Optional<UserSession> findByJwtTokenAndIsActive(
            String jwtToken,
            Boolean isActive
    );

    List<UserSession> findByUserIdAndIsActive(
            Long userId,
            Boolean isActive
    );

    List<UserSession> findByUserId(Long userId);

}