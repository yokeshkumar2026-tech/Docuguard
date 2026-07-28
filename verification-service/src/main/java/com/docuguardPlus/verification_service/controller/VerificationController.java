package com.docuguardPlus.verification_service.controller;
import com.docuguardPlus.verification_service.dto.VerificationRequest;
import com.docuguardPlus.verification_service.dto.VerifyResponse;
import com.docuguardPlus.verification_service.service.VerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/verification")
public class VerificationController {

    @Autowired
    private VerificationService verificationService;

    @PostMapping("/verify")
    public VerifyResponse verifyDocument(@RequestBody VerificationRequest request)throws Exception{
        return verificationService.verifyDocument(request);
    }
}
