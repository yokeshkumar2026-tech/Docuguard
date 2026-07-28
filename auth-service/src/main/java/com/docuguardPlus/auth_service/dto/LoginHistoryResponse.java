package com.docuguardPlus.auth_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class LoginHistoryResponse {

    private Long sessionId;
    private LocalDateTime loginTime;
    private LocalDateTime logoutTime;
    private Boolean isActive;
}