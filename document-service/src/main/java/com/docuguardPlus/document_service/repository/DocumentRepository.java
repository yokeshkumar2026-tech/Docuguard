package com.docuguardPlus.document_service.repository;

import com.docuguardPlus.document_service.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentRepository
        extends JpaRepository<Document, Long> {
    List<Document> findByUserId(Long userId);
}