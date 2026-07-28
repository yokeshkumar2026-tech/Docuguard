package com.docuguardPlus.auth_service.dto;
import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class LoginResponse {
    private String message;
    private Long userId;
    private String email;
    private String role;
    private String token;
}
