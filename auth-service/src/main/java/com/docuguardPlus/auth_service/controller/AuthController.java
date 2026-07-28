package com.docuguardPlus.auth_service.controller;

import com.docuguardPlus.auth_service.dto.*;

import com.docuguardPlus.auth_service.entity.User;
import com.docuguardPlus.auth_service.service.AuthService;

import com.docuguardPlus.auth_service.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtService jwtService;

    @PostMapping("/register")
    public RegisterResponse register(@RequestBody RegisterRequest request){
        return authService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {

        return authService.login(
                request,
                httpRequest
        );
    }

    @GetMapping("/profile")
    public ProfileResponse getProfile(){

        Authentication auth =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        return authService.getProfile(
                auth.getName()
        );
    }
    @GetMapping("/me")
    public String currentUser() {

        Authentication auth =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        return auth.getName();
    }

    @PostMapping("/logout")
    public String logout(
            @RequestHeader("Authorization")
            String authHeader
    ) {

        String token =
                authHeader.substring(7);

        return authService.logout(token);
    }

    @GetMapping("/sessions")
    public List<SessionResponse> getActiveSessions() {

        Authentication auth =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        return authService.getActiveSessions(
                auth.getName()
        );
    }

    @GetMapping("/login-history")
    public List<LoginHistoryResponse> getLoginHistory() {

        Authentication auth =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        return authService.getLoginHistory(
                auth.getName()
        );
    }

    @GetMapping("/role")
    public Object role() {

        Authentication auth =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        return auth.getAuthorities();
    }

    @GetMapping("/admin/test")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminTest() {

        return "Welcome Admin";
    }

    @GetMapping("/user/test")
    @PreAuthorize("hasRole('USER')")
    public String userTest() {

        return "Welcome User";
    }
    @PostMapping("/logout-all")
    public String logoutAllDevices() {

        Authentication auth =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        return authService.logoutAllDevices(
                auth.getName()
        );
    }
    @PostMapping("/forgot-password")
    public String forgotPassword(
            @RequestBody
            ForgotPasswordRequest request
    ) {

        return authService
                .forgotPassword(request);
    }
    @PostMapping("/verify-otp")
    public String verifyOtp(
            @RequestBody
            VerifyOtpRequest request
    ) {

        return authService
                .verifyOtp(request);
    }
    @PostMapping("/reset-password")
    public String resetPassword(
            @RequestBody
            ResetPasswordRequest request
    ) {

        return authService
                .resetPassword(request);
    }
    @PostMapping("/verify-email")
    public String verifyEmail(
            @RequestBody
            VerifyEmailRequest request
    ) {

        return authService
                .verifyEmail(request);
    }
}
