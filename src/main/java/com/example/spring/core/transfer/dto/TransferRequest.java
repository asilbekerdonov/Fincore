package com.example.spring.core.transfer.dto;


import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferRequest(
                                Long id,
                                @NotNull Long fromAccountId,
                              @NotNull Long toAccountId,
                                @Positive @NotNull @Digits(integer = 17, fraction = 2) BigDecimal amount) {
}

