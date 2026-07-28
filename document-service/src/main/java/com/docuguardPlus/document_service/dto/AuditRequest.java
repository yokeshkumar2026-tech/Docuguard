package com.docuguardPlus.document_service.dto;

import lombok.Data;

@Data
public class AuditRequest {

    private Long userId;

    private Long documentId;

    private String action;
}