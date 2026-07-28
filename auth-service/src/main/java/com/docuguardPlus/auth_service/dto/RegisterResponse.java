package com.docuguardPlus.auth_service.dto;

import com.docuguardPlus.auth_service.entity.Role;
import lombok.Data;

@Data
public class RegisterResponse {
    private Long id;
    private String name;
    private String email;
    private Role role;

}
