package com.docuguardPlus.document_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DeleteResponse {

    private Long documentId;

    private String status;
}