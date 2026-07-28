package com.docuguardPlus.auth_service.dto;

import lombok.Data;

@Data
public class VerifyEmailRequest {

    private String email;

    private String otp;
}