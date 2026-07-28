package com.docuguardPlus.document_service.service;

import com.docuguardPlus.document_service.dto.DeleteResponse;
import com.docuguardPlus.document_service.dto.DocumentResponse;
import com.docuguardPlus.document_service.dto.UploadResponse;
import com.docuguardPlus.document_service.entity.Document;
import com.docuguardPlus.document_service.repository.DocumentRepository;
import com.docuguardPlus.document_service.dto.VerifyResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.docuguardPlus.document_service.client.VerificationClient;
import com.docuguardPlus.document_service.dto.VerificationRequest;

import com.docuguardPlus.document_service.client.AuditClient;
import com.docuguardPlus.document_service.dto.AuditRequest;

import com.docuguardPlus.document_service.repository.DocumentShareRepository;
import com.docuguardPlus.document_service.dto.ShareResponse;
import com.docuguardPlus.document_service.entity.DocumentShare;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

import java.security.MessageDigest;
import java.nio.file.Files;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
public class DocumentService {

    @Autowired
    private DocumentRepository documentRepository;
    @Autowired
    private VerificationClient verificationClient;
    @Autowired
    private AuditClient auditClient;
    @Autowired
    private DocumentShareRepository documentShareRepository;

    public UploadResponse uploadDocument(
            MultipartFile file
    ) throws Exception {

        String fileName =
                file.getOriginalFilename();

        String uploadDir = "uploads";

        File directory =
                new File(uploadDir);

        if (!directory.exists()) {
            directory.mkdirs();
        }

        String filePath =
                directory.getAbsolutePath()
                        + File.separator
                        + System.currentTimeMillis()
                        + "_"
                        + fileName;
        String hash =
                generateSHA256Hash(file);



        file.transferTo(
                new File(filePath)
        );

        Document document =
                new Document();

        Long userId =
                (Long) SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getPrincipal();

        document.setUserId(userId);

        document.setFileName(fileName);

        document.setFileType(
                file.getContentType()
        );

        document.setFileSize(
                file.getSize()
        );

        document.setFileHash(hash);

        document.setFilePath(filePath);

        document.setUploadTime(
                LocalDateTime.now()
        );

        document.setIsVerified(false);

        Document savedDocument =
                documentRepository.save(document);
        AuditRequest auditRequest =
                new AuditRequest();

        auditRequest.setUserId(userId);

        auditRequest.setDocumentId(
                savedDocument.getId()
        );

        auditRequest.setAction(
                "UPLOAD"
        );

        auditClient.saveLog(
                auditRequest
        );

        return new UploadResponse(
                "Upload Successful",
                savedDocument.getId()
        );
    }

    public List<DocumentResponse> getMyDocuments() {

        Long userId =
                (Long) SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getPrincipal();

        List<Document> documents =
                documentRepository.findByUserId(userId);

        return documents.stream()
                .map(doc ->
                        new DocumentResponse(
                                doc.getId(),
                                doc.getFileName(),
                                doc.getFileType(),
                                doc.getFileSize(),
                                doc.getUploadTime()
                        ))
                .toList();
    }
    public Document getDocumentById(Long id) {

        return documentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Document not found"));
    }
    private String generateSHA256Hash(
            MultipartFile file
    ) throws Exception {

        MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

        byte[] hashBytes =
                digest.digest(file.getBytes());

        StringBuilder hexString =
                new StringBuilder();

        for(byte b : hashBytes) {

            String hex =
                    Integer.toHexString(
                            0xff & b
                    );

            if(hex.length() == 1) {
                hexString.append('0');
            }

            hexString.append(hex);
        }

        return hexString.toString();
    }
    private String generateSHA256Hash(
            File file
    ) throws Exception {

        MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

        byte[] fileBytes =
                Files.readAllBytes(
                        file.toPath()
                );

        byte[] hashBytes =
                digest.digest(fileBytes);

        StringBuilder hexString =
                new StringBuilder();

        for(byte b : hashBytes) {

            String hex =
                    Integer.toHexString(
                            0xff & b
                    );

            if(hex.length() == 1) {
                hexString.append('0');
            }

            hexString.append(hex);
        }

        return hexString.toString();
    }
    public VerifyResponse verifyDocument(Long documentId) {

        Document document =
                documentRepository.findById(documentId)
                        .orElseThrow(() ->
                                new RuntimeException("Document not found"));

        VerificationRequest request =
                new VerificationRequest(
                        document.getId(),
                        document.getFilePath(),
                        document.getFileHash()
                );

        Long userId =
                (Long) SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getPrincipal();

        AuditRequest auditRequest =
                new AuditRequest();

        auditRequest.setUserId(userId);

        auditRequest.setDocumentId(documentId);

        auditRequest.setAction("VERIFY");

        auditClient.saveLog(auditRequest);

        return verificationClient.verifyDocument(request);
    }

    public DeleteResponse deleteDocument(Long documentId) {

        Document document =
                documentRepository.findById(documentId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Document not found"
                                ));

        File file =
                new File(
                        document.getFilePath()
                );

        boolean deleted =
                file.delete();

        String status;

        if (deleted) {

            documentRepository.delete(document);

            status =
                    "The file was deleted successfully";

        } else {

            status =
                    "Unable to delete the file";
        }

        Long userId =
                (Long) SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getPrincipal();

        AuditRequest auditRequest =
                new AuditRequest();

        auditRequest.setUserId(userId);

        auditRequest.setDocumentId(documentId);

        auditRequest.setAction("DELETE");

        auditClient.saveLog(auditRequest);

        return new DeleteResponse(
                documentId,
                status
        );
    }
    public ShareResponse shareDocument(
            Long documentId
    ) {

        Document document =
                documentRepository.findById(documentId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Document not found"
                                ));

        String token =
                java.util.UUID.randomUUID()
                        .toString();

        DocumentShare share =
                new DocumentShare();

        share.setDocumentId(
                document.getId()
        );

        share.setShareToken(
                token
        );

        share.setCreatedAt(
                LocalDateTime.now()
        );

        share.setExpiryTime(
                LocalDateTime.now()
                        .plusDays(7)
        );

        documentShareRepository.save(
                share
        );

        return new ShareResponse(
                "http://localhost:8081/api/documents/shared/"
                        + token
        );
    }

    public ResponseEntity<Resource>
    downloadSharedDocument(
            String token
    ) throws Exception {

        DocumentShare share =
                documentShareRepository
                        .findByShareToken(token)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Invalid Share Link"
                                ));

        if (share.getExpiryTime()
                .isBefore(LocalDateTime.now())) {

            throw new RuntimeException(
                    "Link Expired"
            );
        }

        Document document =
                documentRepository.findById(
                        share.getDocumentId()
                ).orElseThrow();

        File file =
                new File(
                        document.getFilePath()
                );

        Resource resource =
                new UrlResource(
                        file.toURI()
                );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\""
                                + document.getFileName()
                                + "\""
                )
                .body(resource);
    }
}