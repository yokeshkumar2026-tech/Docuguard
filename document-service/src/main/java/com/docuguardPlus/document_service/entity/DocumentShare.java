package com.docuguardPlus.document_service.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "document_shares")
@Data
public class DocumentShare {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long documentId;

    private String shareToken;

    private LocalDateTime createdAt;

    private LocalDateTime expiryTime;
}