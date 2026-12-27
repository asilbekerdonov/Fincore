package com.example.spring.core.transfer.dto;

import java.math.BigDecimal;

public record TransferStatisticsResponse(
        Long totalTransfers,
        Long successfulTransfers,
        Long pendingTransfers,
        BigDecimal totalSuccessfulAmount
) {
    public TransferStatisticsResponse {
        if (totalSuccessfulAmount == null) {
            totalSuccessfulAmount = BigDecimal.ZERO;
        }

    }


}