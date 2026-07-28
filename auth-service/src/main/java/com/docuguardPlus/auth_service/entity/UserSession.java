package com.docuguardPlus.auth_service.entity;


import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_sessions")
@Data
public class UserSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(columnDefinition = "TEXT")
    private String jwtToken;

    private LocalDateTime loginTime;

    private LocalDateTime logoutTime;

    private Boolean isActive;

    private String ipAddress;

    private String deviceInfo;
}
