package com.docuguardPlus.document_service.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                .cors(cors -> {})
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers("/api/documents/shared/**")
                        .permitAll()

                        .requestMatchers("/api/documents/verify/**")
                        .hasAnyAuthority("HR", "ADMIN")

                        .requestMatchers("/api/documents/upload/**")
                        .hasAuthority("USER")

                        .requestMatchers("/api/documents/share/**")
                        .hasAuthority("USER")

                        .requestMatchers("/api/admin/**")
                        .hasAuthority("ADMIN")

                        .anyRequest()
                        .authenticated()
                )

                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                .httpBasic(httpBasic -> httpBasic.disable());

        return http.build();
    }
}