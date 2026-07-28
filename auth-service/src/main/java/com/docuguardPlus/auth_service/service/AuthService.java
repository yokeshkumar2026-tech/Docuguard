package com.docuguardPlus.auth_service.service;

import com.docuguardPlus.auth_service.dto.*;
import com.docuguardPlus.auth_service.entity.User;
import com.docuguardPlus.auth_service.repository.UserRepository;
import com.docuguardPlus.auth_service.service.JwtService;
import com.docuguardPlus.auth_service.entity.UserSession;
import com.docuguardPlus.auth_service.repository.UserSessionRepository;
import com.docuguardPlus.auth_service.entity.UserSession;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Optional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserSessionRepository userSessionRepository;

    @Autowired
    private EmailService emailService;

    public RegisterResponse register(RegisterRequest request){

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        String otp =
                String.valueOf(
                        (int)((Math.random() * 900000)
                                + 100000)
                );

        user.setOtp(otp);

        user.setOtpExpiry(
                LocalDateTime.now()
                        .plusMinutes(5)
        );

        user.setEmailVerified(false);

        User savedUser = userRepository.save(user);
        emailService.sendOtp(
                user.getEmail(),
                otp
        );
        RegisterResponse response = new RegisterResponse();

        response.setId(savedUser.getId());
        response.setName(savedUser.getName());
        response.setEmail(savedUser.getEmail());
        response.setRole(savedUser.getRole());

        return response;

    }

    public LoginResponse login(
            LoginRequest request,
            HttpServletRequest httpRequest
    ){
        Optional<User> optionalUser = userRepository.findByEmail(request.getEmail());

        if(optionalUser.isEmpty()){
            throw new RuntimeException("user not found");
        }

        User user = optionalUser.get();
        if (!Boolean.TRUE.equals(
                user.getEmailVerified()
        )) {

            throw new RuntimeException(
                    "Please verify your email first"
            );
        }

        boolean isPasswordMatch = passwordEncoder.matches(request.getPassword(), user.getPassword());

        if(!isPasswordMatch){
            throw new RuntimeException("invalid password");
        }
        String token =
                jwtService.genarateToken(
                        user.getId(),
                        user.getEmail(),
                        user.getRole().name()
                );

        String ipAddress =
                httpRequest.getRemoteAddr();
        UserSession session = new UserSession();

        session.setIpAddress(ipAddress);

        String deviceInfo =
                httpRequest.getHeader("User-Agent");

        session.setDeviceInfo(deviceInfo);

        session.setUserId(user.getId());
        session.setJwtToken(token);
        session.setLoginTime(LocalDateTime.now());
        session.setIsActive(true);

        userSessionRepository.save(session);
        return new LoginResponse(
                "Login Successful",
                user.getId(),
                user.getEmail(),
                user.getRole().name(), token
        );
    }

    public ProfileResponse getProfile(String email){

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return new ProfileResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
    public String logout(String token){

        UserSession session =
                userSessionRepository
                        .findByJwtTokenAndIsActive(
                                token,
                                true
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Active session not found"
                                ));

        session.setIsActive(false);

        session.setLogoutTime(
                LocalDateTime.now()
        );

        userSessionRepository.save(session);

        return "Logout Successful";
    }
    public List<SessionResponse> getActiveSessions(
            String email
    ) {

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found"
                        ));

        List<UserSession> sessions =
                userSessionRepository
                        .findByUserIdAndIsActive(
                                user.getId(),
                                true
                        );

        return sessions.stream()
                .map(session ->
                        new SessionResponse(
                                session.getId(),
                                session.getLoginTime(),
                                session.getIsActive()
                        ))
                .toList();
    }
    public List<LoginHistoryResponse> getLoginHistory(
            String email
    ) {

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found"
                        ));

        List<UserSession> sessions =
                userSessionRepository
                        .findByUserId(
                                user.getId()
                        );

        return sessions.stream()
                .map(session ->
                        new LoginHistoryResponse(
                                session.getId(),
                                session.getLoginTime(),
                                session.getLogoutTime(),
                                session.getIsActive()
                        ))
                .toList();
    }

    public String logoutAllDevices(String email) {

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        List<UserSession> sessions =
                userSessionRepository
                        .findByUserIdAndIsActive(
                                user.getId(),
                                true
                        );

        for(UserSession session : sessions) {

            session.setIsActive(false);
            session.setLogoutTime(LocalDateTime.now());

            userSessionRepository.save(session);
        }

        return "Logged out from all devices";
    }

    public String forgotPassword(
            ForgotPasswordRequest request
    ) {

        User user =
                userRepository.findByEmail(
                        request.getEmail()
                ).orElseThrow(() ->
                        new RuntimeException(
                                "User not found"
                        ));

        String otp =
                String.valueOf(
                        (int)((Math.random() * 900000)
                                + 100000)
                );

        user.setOtp(otp);

        user.setOtpExpiry(
                LocalDateTime.now()
                        .plusMinutes(5)
        );

        userRepository.save(user);

        emailService.sendOtp(
                user.getEmail(),
                otp
        );

        return "OTP Generated";
    }

    public String verifyOtp(
            VerifyOtpRequest request
    ) {

        User user =
                userRepository.findByEmail(
                        request.getEmail()
                ).orElseThrow(() ->
                        new RuntimeException(
                                "User not found"
                        ));

        if (!user.getOtp()
                .equals(request.getOtp())) {

            throw new RuntimeException(
                    "Invalid OTP"
            );
        }

        if (user.getOtpExpiry()
                .isBefore(LocalDateTime.now())) {

            throw new RuntimeException(
                    "OTP Expired"
            );
        }

        return "OTP Verified";
    }

    public String resetPassword(
            ResetPasswordRequest request
    ) {

        User user =
                userRepository.findByEmail(
                        request.getEmail()
                ).orElseThrow(() ->
                        new RuntimeException(
                                "User not found"
                        ));

        user.setPassword(
                passwordEncoder.encode(
                        request.getNewPassword()
                )
        );

        user.setOtp(null);
        user.setOtpExpiry(null);

        userRepository.save(user);

        return "Password Reset Successful";
    }

    public String verifyEmail(
            VerifyEmailRequest request
    ) {

        User user =
                userRepository.findByEmail(
                        request.getEmail()
                ).orElseThrow(() ->
                        new RuntimeException(
                                "User not found"
                        ));

        if (!user.getOtp()
                .equals(request.getOtp())) {

            throw new RuntimeException(
                    "Invalid OTP"
            );
        }

        if (user.getOtpExpiry()
                .isBefore(LocalDateTime.now())) {

            throw new RuntimeException(
                    "OTP Expired"
            );
        }

        user.setEmailVerified(true);

        user.setOtp(null);
        user.setOtpExpiry(null);

        userRepository.save(user);

        return "Email Verified Successfully";
    }



}
