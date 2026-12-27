package com.example.spring.core.transfer.tests;

import com.example.spring.core.transfer.service.AdminTransferService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Encoders;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AdminTransferServiceSecurityTest {

    @DynamicPropertySource
    static void jwtProperties(DynamicPropertyRegistry registry) {
        registry.add("jwt.secret", () -> Encoders.BASE64.encode(
                Jwts.SIG.HS256.key().build().getEncoded()));
    }

    @Autowired
    private AdminTransferService service;

    @Test
    void shouldRejectAnonymousCall() {
        assertThrows(AuthenticationCredentialsNotFoundException.class,
                () -> service.getStatistics());
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldRejectUser() {
        assertThrows(AccessDeniedException.class,
                () -> service.getAll(null, null, PageRequest.of(0, 5)));
        assertThrows(AccessDeniedException.class,
                () -> service.getStatistics());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldAllowAdmin() {
        assertNotNull(service.getAll(null, null, PageRequest.of(0, 5)));
        assertNotNull(service.getStatistics());
    }
}