package com.docuguardPlus.auth_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class SessionResponse {

    private Long sessionId;
    private LocalDateTime loginTime;
    private Boolean isActive;
}