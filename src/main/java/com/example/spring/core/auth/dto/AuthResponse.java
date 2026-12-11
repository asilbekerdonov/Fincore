package com.example.spring.core.auth.dto;

    public record AuthResponse(
            String accessToken,
            String refreshToken
    ) {}