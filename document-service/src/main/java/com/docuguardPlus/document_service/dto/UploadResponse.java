package com.docuguardPlus.document_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UploadResponse {

    private String message;
    private Long documentId;
}