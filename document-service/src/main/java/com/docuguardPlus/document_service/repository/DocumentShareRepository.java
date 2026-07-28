package com.docuguardPlus.document_service.repository;

import com.docuguardPlus.document_service.entity.DocumentShare;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DocumentShareRepository
        extends JpaRepository<DocumentShare, Long> {

    Optional<DocumentShare> findByShareToken(
            String shareToken
    );
}