package com.docuguardPlus.verification_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VerificationRequest {

    private Long documentId;

    private String filePath;

    private String originalHash;
}