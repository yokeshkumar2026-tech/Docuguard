package com.docuguardPlus.auth_service.security;

import com.docuguardPlus.auth_service.dto.SecurityErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationEntryPoint
        implements AuthenticationEntryPoint {

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {

        response.setStatus(401);
        response.setContentType("application/json");

        SecurityErrorResponse error =
                new SecurityErrorResponse(
                        "Unauthorized"
                );

        new ObjectMapper()
                .writeValue(
                        response.getOutputStream(),
                        error
                );
    }
}