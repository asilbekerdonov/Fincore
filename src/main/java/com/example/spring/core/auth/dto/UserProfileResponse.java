package com.example.spring.core.auth.dto;

public record UserProfileResponse(
        Long id,
        String email,
        String role,
        String name) {}
