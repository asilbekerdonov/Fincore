package com.example.spring.core.account.dto;

import java.math.BigDecimal;

public record AccountResponse(
        Long id,
        Long ownerId,
        BigDecimal balance
) {}