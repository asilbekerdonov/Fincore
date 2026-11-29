package com.example.spring.core.transfer.mapper;
import com.example.spring.core.transfer.entity.Transfer;
import com.example.spring.core.transfer.dto.TransferResponse;

public final class TransferMapper {

    private TransferMapper() {}

    public static TransferResponse toResponse(Transfer transfer) {
        return new TransferResponse(
                transfer.getId(),
                transfer.getStatus(),
                transfer.getFromAccountId(),
                transfer.getToAccountId(),
                transfer.getAmount(),
                transfer.getCreatedAt()

        );
    }
}
