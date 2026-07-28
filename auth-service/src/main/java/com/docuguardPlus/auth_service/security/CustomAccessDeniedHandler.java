package com.docuguardPlus.auth_service.security;

import com.docuguardPlus.auth_service.dto.SecurityErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAccessDeniedHandler
        implements AccessDeniedHandler {

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException
    ) throws IOException {

        response.setStatus(403);
        response.setContentType("application/json");

        SecurityErrorResponse error =
                new SecurityErrorResponse(
                        "Access Denied"
                );

        new ObjectMapper()
                .writeValue(
                        response.getOutputStream(),
                        error
                );
    }
}