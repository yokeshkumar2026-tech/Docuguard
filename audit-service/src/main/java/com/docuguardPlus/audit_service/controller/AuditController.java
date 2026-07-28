package com.docuguardPlus.audit_service.controller;

import com.docuguardPlus.audit_service.dto.AuditRequest;
import com.docuguardPlus.audit_service.dto.AuditResponse;
import com.docuguardPlus.audit_service.service.AuditService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    @Autowired
    private AuditService auditService;

    @PostMapping("/save")
    public AuditResponse saveLog(
            @RequestBody AuditRequest request
    ) {

        return auditService.saveLog(
                request
        );
    }
}