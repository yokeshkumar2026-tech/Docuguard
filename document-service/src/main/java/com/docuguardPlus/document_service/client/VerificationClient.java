package com.docuguardPlus.document_service.client;

import com.docuguardPlus.document_service.dto.VerificationRequest;
import com.docuguardPlus.document_service.dto.VerifyResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "verification-service"
)
public interface VerificationClient {

    @PostMapping("/api/verification/verify")
    VerifyResponse verifyDocument(
            @RequestBody VerificationRequest request
    );
}