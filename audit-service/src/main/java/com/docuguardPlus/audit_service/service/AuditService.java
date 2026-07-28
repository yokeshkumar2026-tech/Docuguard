package com.docuguardPlus.audit_service.service;

import com.docuguardPlus.audit_service.dto.AuditRequest;
import com.docuguardPlus.audit_service.dto.AuditResponse;
import com.docuguardPlus.audit_service.entity.AuditLog;
import com.docuguardPlus.audit_service.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuditService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    public AuditResponse saveLog(
            AuditRequest request
    ) {

        AuditLog log = new AuditLog();

        log.setUserId(request.getUserId());

        log.setDocumentId(request.getDocumentId());

        log.setAction(request.getAction());

        log.setTimestamp(
                LocalDateTime.now()
        );

        auditLogRepository.save(log);

        return new AuditResponse(
                "Audit Log Saved"
        );
    }
}
