package com.docuguardPlus.document_service.client;

import com.docuguardPlus.document_service.dto.AuditRequest;
import com.docuguardPlus.document_service.dto.AuditResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "audit-service"
)
public interface AuditClient {

    @PostMapping("/api/audit/save")
    AuditResponse saveLog(
            @RequestBody AuditRequest request
    );
}