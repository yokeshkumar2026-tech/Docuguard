package com.docuguardPlus.auth_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class ProfileResponse {
    private Long id;
    private String name;
    private String email;
    private String role;
}
