package com.example.spring.core.events;

import java.math.BigDecimal;
import java.time.Instant;


public record TransferCompletedEvent(
        Long transferId,
        long fromAccountId,
        long toAccountId,
        BigDecimal amount,
        Instant completedAt
){

}
