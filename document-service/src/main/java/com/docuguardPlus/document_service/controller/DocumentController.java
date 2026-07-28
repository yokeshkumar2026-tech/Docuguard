package com.docuguardPlus.document_service.controller;

import com.docuguardPlus.document_service.service.DocumentService;

import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.docuguardPlus.document_service.dto.DocumentResponse;
import com.docuguardPlus.document_service.dto.VerifyResponse;
import com.docuguardPlus.document_service.dto.DeleteResponse;
import com.docuguardPlus.document_service.dto.UploadResponse;

import com.docuguardPlus.document_service.entity.Document;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import com.docuguardPlus.document_service.dto.ShareResponse;
import com.docuguardPlus.document_service.repository.DocumentShareRepository;

import java.io.File;
import java.net.MalformedURLException;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    @PostMapping("/upload")
    public UploadResponse upload(
            @RequestParam("file")
            MultipartFile file
    ) throws Exception {

        return documentService
                .uploadDocument(file);
    }

    @GetMapping("/my-documents")
    public List<DocumentResponse> getMyDocuments() {

        return documentService.getMyDocuments();
    }
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long id
    ) throws MalformedURLException {

        Document document =
                documentService.getDocumentById(id);

        File file =
                new File(document.getFilePath());

        Resource resource =
                new UrlResource(file.toURI());

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" +
                                document.getFileName() +
                                "\""
                )
                .body(resource);
    }
    @GetMapping("/verify/{id}")
    public VerifyResponse verifyDocument(
            @PathVariable Long id
    ) throws Exception {

        return documentService
                .verifyDocument(id);
    }

    @DeleteMapping("/{id}")
    public DeleteResponse deleteDocument(
            @PathVariable Long id
    ) {

        return documentService
                .deleteDocument(id);
    }

    @GetMapping("/share/{id}")
    public ShareResponse shareDocument(
            @PathVariable Long id
    ) {

        return documentService
                .shareDocument(id);
    }
    @GetMapping("/shared/{token}")
    public ResponseEntity<Resource> downloadSharedDocument(
            @PathVariable String token
    ) throws Exception {

        return documentService
                .downloadSharedDocument(token);
    }

}