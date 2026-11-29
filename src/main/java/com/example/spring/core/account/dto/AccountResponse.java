package com.example.spring.core.account.dto;

import java.math.BigDecimal;

public record AccountResponse(Long id, String owner, BigDecimal balance) {

}
